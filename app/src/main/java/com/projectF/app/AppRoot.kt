package com.projectF.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.projectF.app.data.AuthRepository
import com.projectF.app.data.GameRepository
import com.projectF.app.data.toUserMessage
import com.projectF.app.model.CLASSIC_PROGRAM
import com.projectF.app.model.DAILY_TASKS_XP
import com.projectF.app.model.DEFAULT_PROGRAMS
import com.projectF.app.model.DEFAULT_QUESTS
import com.projectF.app.model.DailyItem
import com.projectF.app.model.GameClock
import com.projectF.app.model.LeaderboardEntry
import com.projectF.app.model.MISSED_DAYS_TO_WIPE
import com.projectF.app.model.PlayerState
import com.projectF.app.model.QUEST_XP
import com.projectF.app.model.SavedGame
import com.projectF.app.model.WorkoutProgram
import com.projectF.app.model.addTotal
import com.projectF.app.model.addXp
import com.projectF.app.model.adjusted
import com.projectF.app.model.buildQuests
import com.projectF.app.model.buildTasks
import com.projectF.app.model.missedDaysAfter
import com.projectF.app.model.programTargetsOf
import com.projectF.app.model.programsWithTargets
import com.projectF.app.model.spendPoint
import com.projectF.app.model.toDailyItem
import com.projectF.app.model.utcToday
import com.projectF.app.ui.screens.DailyTaskScreen
import com.projectF.app.ui.screens.DaysOffScreen
import com.projectF.app.ui.screens.HomeScreen
import com.projectF.app.ui.screens.LeaderboardScreen
import com.projectF.app.ui.screens.LoadingScreen
import com.projectF.app.ui.screens.LoginScreen
import com.projectF.app.ui.screens.MenuScreen
import com.projectF.app.ui.screens.ProfileScreen
import com.projectF.app.ui.screens.RegistrationScreen
import com.projectF.app.ui.screens.SettingsScreen
import com.projectF.app.ui.screens.SpendPointsScreen
import com.projectF.app.ui.screens.WorkoutTypeScreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.DayOfWeek
import java.time.LocalDate

private const val NICKNAME_COOLDOWN_DAYS = 5L
private const val DAY_MILLIS = 24L * 60 * 60 * 1000

private enum class Screen {
    LOADING, LOGIN, REGISTRATION, DAYS_OFF, HOME, DAILY, SPEND_POINTS, PROFILE, SETTINGS,
    WORKOUT_TYPE, MENU, LEADERBOARD
}

/**
 * Root of the app: navigation, game logic and the link to Firebase.
 *
 * All game data lives in the state below. It is loaded from the cloud after login
 * and saved back automatically (half a second after every change).
 */
@Composable
fun AppRoot() {
    val scope = rememberCoroutineScope()
    val backStack = remember { mutableStateListOf(Screen.LOADING) }

    // ---- session ----
    var uid by remember { mutableStateOf<String?>(null) }
    var loaded by remember { mutableStateOf(false) } // true = game state is loaded, saving is on
    var loginError by remember { mutableStateOf<String?>(null) }

    // ---- saved game state ----
    var player by remember { mutableStateOf(PlayerState()) }
    var anonymous by remember { mutableStateOf(false) }
    var daysOff by remember { mutableStateOf(emptySet<DayOfWeek>()) }
    var onboardingDone by remember { mutableStateOf(false) }
    var lastNicknameChange by remember { mutableStateOf<Long?>(null) }
    var missedInRow by remember { mutableStateOf(0) }
    var programs by remember { mutableStateOf<List<WorkoutProgram>>(DEFAULT_PROGRAMS) }
    var equippedId by remember { mutableStateOf(CLASSIC_PROGRAM.id) }

    // Daily cycle. Days are counted in UTC (server time).
    var today by remember { mutableStateOf<LocalDate>(utcToday()) }
    var finishedToday by remember { mutableStateOf(false) }
    var tasksProgramId by remember { mutableStateOf(CLASSIC_PROGRAM.id) }
    val tasks = remember {
        mutableStateListOf<DailyItem>().apply {
            addAll(CLASSIC_PROGRAM.exercises.map { it.toDailyItem() })
        }
    }
    val quests = remember {
        mutableStateListOf<DailyItem>().apply { addAll(DEFAULT_QUESTS) }
    }

    // ---- leaderboard (loaded when the screen is opened) ----
    var board by remember { mutableStateOf<List<LeaderboardEntry>>(emptyList()) }
    var boardLoading by remember { mutableStateOf(false) }
    var boardError by remember { mutableStateOf<String?>(null) }

    // Everything that is stored in the cloud, in one object.
    val snapshot = SavedGame(
        player = player,
        daysOff = daysOff,
        anonymous = anonymous,
        onboardingDone = onboardingDone,
        lastNicknameChange = lastNicknameChange,
        missedInRow = missedInRow,
        equippedId = equippedId,
        programTargets = programTargetsOf(programs),
        day = today.toString(),
        finishedToday = finishedToday,
        tasksProgramId = tasksProgramId,
        taskCurrent = tasks.associate { it.id to it.current },
        taskTarget = tasks.associate { it.id to it.target },
        questCurrent = quests.associate { it.id to it.current }
    )

    // ---- navigation helpers ----
    fun open(to: Screen) {
        backStack.add(to)
    }

    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun replaceAll(to: Screen) {
        backStack.clear()
        backStack.add(to)
    }

    // ---- daily logic ----
    fun equippedProgram(): WorkoutProgram =
        programs.firstOrNull { it.id == equippedId } ?: programs.first()

    fun isDayOff(): Boolean = today.dayOfWeek in daysOff

    fun resetTasks() {
        val program = equippedProgram()
        tasksProgramId = program.id
        tasks.clear()
        tasks.addAll(program.exercises.map { it.toDailyItem() })
    }

    fun resetQuests() {
        quests.clear()
        quests.addAll(DEFAULT_QUESTS)
    }

    /** Program changes apply now only if today's tasks are untouched; otherwise tomorrow. */
    fun applyProgramChange() {
        if (!finishedToday && tasks.all { it.current == 0 }) resetTasks()
    }

    fun rollOver(newDay: LocalDate) {
        val missed = missedDaysAfter(today, finishedToday, newDay, daysOff, missedInRow)
        if (missed >= MISSED_DAYS_TO_WIPE) {
            // Two days missed in a row: all progress is lost (account and settings stay).
            player = PlayerState(nickname = player.nickname)
            missedInRow = 0
        } else {
            // One missed day is forgiven: the streak stays as it is.
            missedInRow = missed
        }
        today = newDay
        finishedToday = false
        resetTasks()
        resetQuests()
    }

    fun addProgress(id: String) {
        if (finishedToday || isDayOff()) return

        val taskIndex = tasks.indexOfFirst { it.id == id }
        if (taskIndex >= 0) {
            val item = tasks[taskIndex]
            val added = minOf(item.step, item.target - item.current)
            if (added > 0) {
                tasks[taskIndex] = item.copy(current = item.current + added)
                player = player.addTotal(item.id, added)
            }
            return
        }

        val questIndex = quests.indexOfFirst { it.id == id }
        if (questIndex >= 0) {
            val item = quests[questIndex]
            val added = minOf(item.step, item.target - item.current)
            if (added > 0) {
                val updated = item.copy(current = item.current + added)
                quests[questIndex] = updated
                // The 50 XP are paid right away when the quest is completed.
                if (updated.isDone) player = player.addXp(QUEST_XP)
            }
        }
    }

    // ---- loading / resetting the game state ----
    fun applyGame(game: SavedGame) {
        player = game.player
        daysOff = game.daysOff
        anonymous = game.anonymous
        onboardingDone = game.onboardingDone
        lastNicknameChange = game.lastNicknameChange
        missedInRow = game.missedInRow
        programs = programsWithTargets(game.programTargets)
        equippedId = game.equippedId
        today = runCatching { LocalDate.parse(game.day) }.getOrDefault(utcToday())
        finishedToday = game.finishedToday
        tasksProgramId = game.tasksProgramId
        tasks.clear()
        tasks.addAll(buildTasks(game.tasksProgramId, game.taskCurrent, game.taskTarget))
        quests.clear()
        quests.addAll(buildQuests(game.questCurrent))
    }

    /** Empty local state (after log out or delete). Nothing is saved while loaded = false. */
    fun resetLocalState() {
        applyGame(SavedGame.fresh("Player", utcToday().toString()))
    }

    /** Loads the player from the cloud and opens the game. Throws on errors. */
    suspend fun enterGame(userId: String) {
        GameRepository.syncClock(userId)
        val game = GameRepository.load(userId) ?: SavedGame.fresh("Player", utcToday().toString())
        applyGame(game)
        uid = userId
        // Catch up with days that passed while the app was closed.
        val now = utcToday()
        if (now.isAfter(today)) rollOver(now)
        loaded = true
        replaceAll(if (onboardingDone) Screen.HOME else Screen.DAYS_OFF)
    }

    /** Runs [block] in the background and reports null (success) or an error text. */
    fun launchWithResult(
        onResult: (String?) -> Unit,
        wrongCredentials: String = "Wrong email or password",
        block: suspend () -> Unit
    ) {
        scope.launch {
            val error = try {
                block()
                null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.toUserMessage(wrongCredentials)
            }
            onResult(error)
        }
    }

    fun loadBoard() {
        scope.launch {
            boardLoading = true
            boardError = null
            try {
                board = GameRepository.leaderboard()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                boardError = e.toUserMessage()
            }
            boardLoading = false
        }
    }

    fun logout() {
        val id = uid
        scope.launch {
            if (id != null && loaded) {
                // Last save before leaving (gives up after 3 seconds, for example when offline).
                try {
                    withTimeoutOrNull(3000) { GameRepository.save(id, snapshot) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // ignore: the data was saved automatically a moment ago anyway
                }
            }
            loaded = false
            uid = null
            AuthRepository.logout()
            resetLocalState()
            loginError = null
            replaceAll(Screen.LOGIN)
        }
    }

    fun nicknameDaysLeft(): Int {
        val last = lastNicknameChange ?: return 0
        val remaining = last + NICKNAME_COOLDOWN_DAYS * DAY_MILLIS - GameClock.nowMillis()
        return if (remaining <= 0) 0 else ((remaining + DAY_MILLIS - 1) / DAY_MILLIS).toInt()
    }

    // ---- effects ----

    // Start: splash, then login screen or straight into the game if already signed in.
    LaunchedEffect(Unit) {
        delay(1000)
        val current = AuthRepository.currentUid
        if (current == null) {
            replaceAll(Screen.LOGIN)
        } else {
            try {
                enterGame(current)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                loginError = "Could not load your data: ${e.toUserMessage()}"
                replaceAll(Screen.LOGIN)
            }
        }
    }

    // Daily reset: checks the UTC date every 30 seconds.
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            val now = utcToday()
            if (loaded && now.isAfter(today)) rollOver(now)
        }
    }

    // Auto-save: half a second after the last change.
    LaunchedEffect(snapshot, uid, loaded) {
        val id = uid
        if (loaded && id != null) {
            delay(500)
            try {
                GameRepository.save(id, snapshot)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // No internet or similar: the next change saves again.
            }
        }
    }

    // Leaderboard entry follows nickname, level and Anonymous Mode.
    LaunchedEffect(uid, loaded, player.nickname, player.level, anonymous) {
        val id = uid
        if (loaded && id != null) {
            try {
                if (anonymous) {
                    GameRepository.removeScore(id)
                } else {
                    GameRepository.publishScore(id, player.nickname, player.level)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // ignore: it is sent again with the next change
            }
        }
    }

    BackHandler(enabled = backStack.size > 1) { back() }

    Crossfade(targetState = backStack.last(), label = "screen") { screen ->
        when (screen) {
            Screen.LOADING -> LoadingScreen()

            Screen.LOGIN -> LoginScreen(
                initialError = loginError,
                onLogin = { mail, pass, onResult ->
                    launchWithResult(onResult) {
                        val userId = AuthRepository.login(mail, pass)
                        enterGame(userId)
                    }
                },
                onRegister = { replaceAll(Screen.REGISTRATION) }
            )

            Screen.REGISTRATION -> RegistrationScreen(
                onConfirm = { nickname, mail, pass, onResult ->
                    launchWithResult(onResult) {
                        val newUid = AuthRepository.register(mail, pass)
                        GameRepository.syncClock(newUid)
                        val fresh = SavedGame.fresh(nickname, utcToday().toString())
                        GameRepository.save(newUid, fresh)
                        applyGame(fresh)
                        uid = newUid
                        loaded = true
                        replaceAll(Screen.DAYS_OFF)
                    }
                },
                onLogin = {
                    loginError = null
                    replaceAll(Screen.LOGIN)
                }
            )

            Screen.DAYS_OFF -> DaysOffScreen(
                initialDaysOff = daysOff,
                onConfirm = { selected ->
                    daysOff = selected
                    if (!onboardingDone) {
                        onboardingDone = true
                        replaceAll(Screen.HOME)
                    } else {
                        back()
                    }
                },
                onBack = if (!onboardingDone) null else ({ back() })
            )

            Screen.HOME -> HomeScreen(
                player = player,
                onSettings = { open(Screen.SETTINGS) },
                onProfile = { open(Screen.PROFILE) },
                onDailyTask = { open(Screen.DAILY) },
                onSpendPoints = { open(Screen.SPEND_POINTS) },
                onMenu = { open(Screen.MENU) }
            )

            Screen.DAILY -> {
                val dayOff = isDayOff()
                val locked = finishedToday || dayOff
                DailyTaskScreen(
                    tasks = tasks,
                    quests = quests,
                    locked = locked,
                    canFinish = !locked && tasks.all { it.isDone },
                    statusMessage = when {
                        dayOff -> "Today is your day off. Rest up!"
                        finishedToday -> "Today's tasks are complete. See you tomorrow!"
                        else -> null
                    },
                    onAdd = { id -> addProgress(id) },
                    onFinish = {
                        if (!locked && tasks.all { it.isDone }) {
                            // Quests already paid their XP when they were completed.
                            val xp = DAILY_TASKS_XP
                            player = player.addXp(xp).let { it.copy(streakDays = it.streakDays + 1) }
                            finishedToday = true
                        }
                        back()
                    },
                    onBack = { back() }
                )
            }

            Screen.SPEND_POINTS -> SpendPointsScreen(
                player = player,
                onSpend = { attribute -> player = player.spendPoint(attribute) },
                onBack = { back() }
            )

            Screen.PROFILE -> ProfileScreen(
                player = player,
                onBack = { back() }
            )

            Screen.SETTINGS -> SettingsScreen(
                nickname = player.nickname,
                nicknameDaysLeft = nicknameDaysLeft(),
                anonymousMode = anonymous,
                onChangeNickname = { newName ->
                    if (newName != player.nickname) {
                        player = player.copy(nickname = newName)
                        lastNicknameChange = GameClock.nowMillis()
                    }
                },
                onChangeEmail = { newEmail, pass, onResult ->
                    launchWithResult(onResult, "Wrong password") {
                        AuthRepository.changeEmail(newEmail, pass)
                    }
                },
                onAnonymousModeChange = { anonymous = it },
                onChangeWorkoutType = { open(Screen.WORKOUT_TYPE) },
                onChangeDaysOff = { open(Screen.DAYS_OFF) },
                onLogout = { logout() },
                onDeleteAccount = { pass, onResult ->
                    val id = uid
                    if (id == null) {
                        onResult("You are not signed in")
                    } else {
                        launchWithResult(onResult, "Wrong password") {
                            AuthRepository.reauthenticate(pass)
                            loaded = false // stop auto-save, otherwise it would recreate the data
                            try {
                                GameRepository.deleteAll(id)
                                AuthRepository.deleteUser()
                            } catch (e: Exception) {
                                loaded = true
                                throw e
                            }
                            uid = null
                            resetLocalState()
                            replaceAll(Screen.REGISTRATION)
                        }
                    }
                },
                onBack = { back() }
            )

            Screen.WORKOUT_TYPE -> WorkoutTypeScreen(
                programs = programs,
                equippedId = equippedId,
                onEquip = { id ->
                    equippedId = id
                    applyProgramChange()
                },
                onAdjust = { programId, exerciseId, direction ->
                    programs = programs.map {
                        if (it.id == programId) it.adjusted(exerciseId, direction) else it
                    }
                    applyProgramChange()
                },
                onBack = { back() }
            )

            Screen.MENU -> MenuScreen(
                onLeaderboard = {
                    loadBoard()
                    open(Screen.LEADERBOARD)
                },
                onBack = { back() }
            )

            Screen.LEADERBOARD -> LeaderboardScreen(
                entries = board,
                loading = boardLoading,
                error = boardError,
                onBack = { back() }
            )
        }
    }
}
