package com.example.myapplication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Base64
import android.Manifest
import android.os.PowerManager
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.res.Configuration
import java.util.Locale
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.draganddrop.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.draganddrop.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import com.example.myapplication.ui.theme.MyApplicationTheme
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import dev.jeziellago.compose.markdowntext.MarkdownText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class AppRelease(val version: String, val downloadUrl: String, val isPreRelease: Boolean, val body: String = "", val downloadCount: Int = 0, val assetName: String = "")
data class OpenSourceApp(
    val id: String, val name: String, val owner: String, val platform: String,
    val description: String, val repoUrl: String, val avatarUrl: String,
    val preFetchedReleases: List<AppRelease>? = null
)
data class UserProfile(val name: String, val login: String, val avatarUrl: String, val bio: String, val platform: String, val followers: Int = 0)
data class SimpleRepo(val name: String, val owner: String, val description: String, val htmlUrl: String, val stars: Int, val avatarUrl: String = "", val defaultBranch: String = "main", val isPrivate: Boolean = false)
data class ProjectFile(val name: String, val path: String, val type: String, val sha: String, val downloadUrl: String?)
data class DownloadInfo(val progress: String = "", val isDownloading: Boolean = false, val isDownloaded: Boolean = false)
data class Issue(val id: String, val number: Int, val title: String, val body: String, val state: String, val user: String, val userAvatar: String, val comments: Int, val nodeId: String? = null)
data class IssueComment(val id: String, val body: String, val user: String, val userAvatar: String, val reactions: Int, val myReactionId: String? = null)
data class PullRequest(val id: String, val number: Int, val title: String, val body: String, val state: String, val user: String, val userAvatar: String, val comments: Int, val createdAt: String, val headLabel: String? = null)
data class RepoStats(val stars: Int, val forks: Int, val watchers: Int, val language: String, val createdAt: String)
data class ReleaseAsset(val id: String, val name: String, val downloadUrl: String, val size: Long, val downloadCount: Int)
data class FullRelease(val id: String, val tagName: String, val name: String, val body: String, val isPreRelease: Boolean, val assets: List<ReleaseAsset>, val htmlUrl: String)
data class InstalledApp(val packageName: String, val label: String, val version: String, val icon: Drawable?, val platform: String, val owner: String, val appName: String)
data class DeviceAppItem(val packageName: String, val label: String, val isSystemApp: Boolean, val icon: Drawable? = null)
data class RepoApkGroup(val repoKey: String, val platform: String, val owner: String, val appName: String, val files: List<File>)


private fun getStringResId(key: String): Int {
    return when (key) {
        "tab_search" -> R.string.tab_search
        "tab_apk_manager" -> R.string.tab_apk_manager
        "tab_account" -> R.string.tab_account
        "tab_settings" -> R.string.tab_settings
        "search_title" -> R.string.search_title
        "search_hint" -> R.string.search_hint
        "status_loading_repo" -> R.string.status_loading_repo
        "status_no_apks" -> R.string.status_no_apks
        "status_no_project" -> R.string.status_no_project
        "status_searching" -> R.string.status_searching
        "status_no_apps_found" -> R.string.status_no_apps_found
        "status_error" -> R.string.status_error
        "by" -> R.string.by
        "followers" -> R.string.followers
        "description" -> R.string.description
        "no_releases" -> R.string.no_releases
        "stable_release" -> R.string.stable_release
        "pre_release" -> R.string.pre_release
        "downloading" -> R.string.downloading
        "download_apk" -> R.string.download_apk
        "already_downloaded" -> R.string.already_downloaded
        "select_version" -> R.string.select_version
        "select_asset" -> R.string.select_asset
        "stable_build" -> R.string.stable_build
        "beta_experimental" -> R.string.beta_experimental
        "apk_manager_title" -> R.string.apk_manager_title
        "apk_manager_subtitle" -> R.string.apk_manager_subtitle
        "no_apks_downloaded" -> R.string.no_apks_downloaded
        "install" -> R.string.install
        "repair" -> R.string.repair
        "apk_corrupted" -> R.string.apk_corrupted
        "repairing" -> R.string.repairing
        "delete_apk" -> R.string.delete_apk
        "issues" -> R.string.issues
        "open" -> R.string.open
        "closed" -> R.string.closed
        "no_issues" -> R.string.no_issues
        "new_issue" -> R.string.new_issue
        "title" -> R.string.title
        "body" -> R.string.body
        "post" -> R.string.post
        "comments" -> R.string.comments
        "write_comment" -> R.string.write_comment
        "settings_title" -> R.string.settings_title
        "design" -> R.string.design
        "language" -> R.string.language
        "select_design" -> R.string.select_design
        "select_language" -> R.string.select_language
        "theme_system" -> R.string.theme_system
        "theme_light" -> R.string.theme_light
        "theme_dark" -> R.string.theme_dark
        "profile_edit_title" -> R.string.profile_edit_title
        "display_name" -> R.string.display_name
        "bio" -> R.string.bio
        "save" -> R.string.save
        "cancel" -> R.string.cancel
        "tap_to_edit" -> R.string.tap_to_edit
        "change_token" -> R.string.change_token
        "my_repositories" -> R.string.my_repositories
        "my_repository_editor" -> R.string.my_repository_editor
        "starred" -> R.string.starred
        "login_title" -> R.string.login_title
        "personal_access_token" -> R.string.personal_access_token
        "search_apps_hint" -> R.string.search_apps_hint
        "loading_profile" -> R.string.loading_profile
        "no_apps" -> R.string.no_apps
        "delete" -> R.string.delete
        "rename" -> R.string.rename
        "rename_project_title" -> R.string.rename_project_title
        "new_name" -> R.string.new_name
        "new_github_project" -> R.string.new_github_project
        "project_name" -> R.string.project_name
        "private_repository" -> R.string.private_repository
        "create" -> R.string.create
        "delete_project_title" -> R.string.delete_project_title
        "delete_project_confirm" -> R.string.delete_project_confirm
        "delete_issue_title" -> R.string.delete_issue_title
        "delete_issue_confirm" -> R.string.delete_issue_confirm
        "delete_comment_title" -> R.string.delete_comment_title
        "delete_comment_confirm" -> R.string.delete_comment_confirm
        "yes_delete" -> R.string.yes_delete
        "uploaded" -> R.string.uploaded
        "upload_image" -> R.string.upload_image
        "edit_via_app" -> R.string.edit_via_app
        "upload_via_app" -> R.string.upload_via_app
        "mb_loaded" -> R.string.mb_loaded
        "stable_releases_header" -> R.string.stable_releases_header
        "pre_releases_header" -> R.string.pre_releases_header
        "changelog" -> R.string.changelog
        "tutorial" -> R.string.tutorial
        "repo_private" -> R.string.repo_private
        "repo_public" -> R.string.repo_public
        "github_tutorial_title" -> R.string.github_tutorial_title
        "github_tutorial_step1" -> R.string.github_tutorial_step1
        "github_tutorial_step2" -> R.string.github_tutorial_step2
        "github_tutorial_step3" -> R.string.github_tutorial_step3
        "github_tutorial_step4" -> R.string.github_tutorial_step4
        "github_tutorial_step5" -> R.string.github_tutorial_step5
        "github_tutorial_step6" -> R.string.github_tutorial_step6
        "github_tutorial_step7" -> R.string.github_tutorial_step7
        "github_tutorial_step8" -> R.string.github_tutorial_step8
        "codeberg_tutorial_title" -> R.string.codeberg_tutorial_title
        "codeberg_tutorial_step1" -> R.string.codeberg_tutorial_step1
        "codeberg_tutorial_step2" -> R.string.codeberg_tutorial_step2
        "codeberg_tutorial_step3" -> R.string.codeberg_tutorial_step3
        "codeberg_tutorial_step4" -> R.string.codeberg_tutorial_step4
        "codeberg_tutorial_step5" -> R.string.codeberg_tutorial_step5
        "codeberg_tutorial_step6" -> R.string.codeberg_tutorial_step6
        "codeberg_tutorial_step7" -> R.string.codeberg_tutorial_step7
        "codeberg_tutorial_step8" -> R.string.codeberg_tutorial_step8
        "version" -> R.string.version
        "updates" -> R.string.updates
        "update_available" -> R.string.update_available
        "update_now" -> R.string.update_now
        "current_version" -> R.string.current_version
        "new_version" -> R.string.new_version
        "download_complete" -> R.string.download_complete
        "automatic_updates" -> R.string.automatic_updates
        "on" -> R.string.on
        "off" -> R.string.off
        "later" -> R.string.later
        "changelog_title" -> R.string.changelog_title
        "repo_stats" -> R.string.repo_stats
        "stars" -> R.string.stars
        "forks" -> R.string.forks
        "watchers" -> R.string.watchers
        "created_at" -> R.string.created_at
        "total_downloads" -> R.string.total_downloads
        "downloads_per_version" -> R.string.downloads_per_version
        "pull_requests" -> R.string.pull_requests
        "select_action" -> R.string.select_action
        "editor" -> R.string.editor
        "merge" -> R.string.merge
        "merge_confirm" -> R.string.merge_confirm
        "yes_merge" -> R.string.yes_merge
        "no_pull_requests" -> R.string.no_pull_requests
        "merged" -> R.string.merged
        "category_appearance" -> R.string.category_appearance
        "category_system" -> R.string.category_system
        "category_updates" -> R.string.category_updates
        "auto_delete_apk" -> R.string.auto_delete_apk
        "auto_add_apps" -> R.string.auto_add_apps
        "release_channel" -> R.string.release_channel
        "channel_newest" -> R.string.channel_newest
        "channel_stable" -> R.string.channel_stable
        "channel_prerelease" -> R.string.channel_prerelease
        "searching_updates" -> R.string.searching_updates
        "no_update_found" -> R.string.no_update_found
        "update_available_msg" -> R.string.update_available_msg
        "update_button" -> R.string.update_button
        "source_code" -> R.string.source_code
        "no_access" -> R.string.no_access
        "releases" -> R.string.releases
        "edit_release" -> R.string.edit_release
        "assets" -> R.string.assets
        "add_asset" -> R.string.add_asset
        "tag_name" -> R.string.tag_name
        "release_title" -> R.string.release_title
        "delete_release" -> R.string.delete_release
        "delete_release_confirm" -> R.string.delete_release_confirm
        "edit_changelog" -> R.string.edit_changelog
        "select_tag" -> R.string.select_tag
        "accent_color" -> R.string.accent_color
        "accent_blue" -> R.string.accent_blue
        "accent_green" -> R.string.accent_green
        "accent_red" -> R.string.accent_red
        "accent_standard" -> R.string.accent_standard
        "accent_material3" -> R.string.accent_material3
        "tab_apks" -> R.string.tab_apks
        "tab_apps" -> R.string.tab_apps
        "open_app" -> R.string.open_app
        "uninstall" -> R.string.uninstall
        "update_notice" -> R.string.update_notice
        "import_app_title" -> R.string.import_app_title
        "import_from_device" -> R.string.import_from_device
        "import_from_repo" -> R.string.import_from_repo
        "select_app_to_link" -> R.string.select_app_to_link
        "link_with_repo" -> R.string.link_with_repo
        "app_imported_success" -> R.string.app_imported_success
        "search_repos_to_link" -> R.string.search_repos_to_link
        "verifying" -> R.string.verifying
        "checking_version" -> R.string.checking_version
        "version_mismatch" -> R.string.version_mismatch
        "no_apk_found" -> R.string.no_apk_found
        "package_mismatch" -> R.string.package_mismatch
        "open_browser_title" -> R.string.open_browser_title
        "open_browser_message" -> R.string.open_browser_message
        "proceed" -> R.string.proceed
        "system_app" -> R.string.system_app
        "user_app" -> R.string.user_app
        "versions_available" -> R.string.versions_available
        "close" -> R.string.close
        "versions_count" -> R.string.versions_count
        "create_new_release" -> R.string.create_new_release
        "create_tag_prompt" -> R.string.create_tag_prompt
        "staged_uploads" -> R.string.staged_uploads
        "create_new_tag" -> R.string.create_new_tag
        "enter_tag_name" -> R.string.enter_tag_name
        "finishing" -> R.string.finishing
        "update_notification" -> R.string.update_notification
        "update_notification_interval" -> R.string.update_notification_interval
        "interval_off" -> R.string.interval_off
        "interval_1min" -> R.string.interval_1min
        "interval_3min" -> R.string.interval_3min
        "interval_5min" -> R.string.interval_5min
        "setup_title" -> R.string.setup_title
        "setup_step1_title" -> R.string.setup_step1_title
        "setup_step1_btn" -> R.string.setup_step1_btn
        "setup_step1_done" -> R.string.setup_step1_done
        "setup_step2_title" -> R.string.setup_step2_title
        "setup_step2_btn" -> R.string.setup_step2_btn
        "setup_step2_done" -> R.string.setup_step2_done
        "setup_btn_manage" -> R.string.setup_btn_manage
        "setup_confirm" -> R.string.setup_confirm
        "notification_single_update" -> R.string.notification_single_update
        "notification_multiple_updates" -> R.string.notification_multiple_updates
        "notification_store_update" -> R.string.notification_store_update
        "app_store_update_notification" -> R.string.app_store_update_notification
        else -> 0
    }
}

private val localizedContextCache = java.util.concurrent.ConcurrentHashMap<String, Context>()

fun t(ctx: Context, key: String, lang: String = ""): String {
    val resId = getStringResId(key)
    if (resId == 0) return key
    if (lang == "de" || lang == "en" || lang == "zh") {
        val localizedContext = localizedContextCache.getOrPut(lang) {
            val config = Configuration(ctx.resources.configuration)
            config.setLocale(Locale.forLanguageTag(lang))
            ctx.createConfigurationContext(config)
        }
        return localizedContext.getString(resId)
    }
    return ctx.getString(resId)
}

fun t(key: String, lang: String = ""): String {
    val ctx = MainActivity.appContext ?: return key
    return t(ctx, key, lang)
}

private fun getFileName(context: Context, uri: android.net.Uri): String {
    var name = ""
    try {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    name = it.getString(nameIndex)
                }
            }
        }
    } catch (e: Exception) {}
    if (name.isEmpty()) {
        name = uri.path?.substringAfterLast('/') ?: "upload_${System.currentTimeMillis()}"
    }
    return name
}

class MainActivity : AppCompatActivity() {
    companion object {
        var appContext: Context? = null
    }

    private val sharedText = mutableStateOf<String?>(null)
    private val pendingNavOpenApkManagerApps = mutableStateOf(false)
    private val pendingNavTargetPackageName = mutableStateOf<String?>(null)
    private val pendingNavOpenAppStoreUpdates = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appContext = applicationContext
        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)

        val interval = sharedPrefs.getInt("UPDATE_NOTIFICATION_INTERVAL", 0)
        if (interval > 0) {
            UpdateCheckScheduler.scheduleUpdateCheck(applicationContext, interval)
        }
        val storeInterval = sharedPrefs.getInt("APP_STORE_UPDATE_NOTIFICATION_INTERVAL", 0)
        if (storeInterval > 0) {
            UpdateCheckScheduler.scheduleStoreUpdateCheck(applicationContext, storeInterval)
        }

        handleIntent(intent)
        setContent {
            val themeSetting = remember { mutableStateOf(sharedPrefs.getString("THEME_SETTING", "System") ?: "System") }
            val accentColorSetting = remember { mutableStateOf(sharedPrefs.getString("ACCENT_COLOR_SETTING", "Standard") ?: "Standard") }
            val isDarkTheme = when (themeSetting.value) {
                "Light" -> false
                "Dark" -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            MyApplicationTheme(darkTheme = isDarkTheme, accentColor = accentColorSetting.value, dynamicColor = false) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    OpenSourceStoreApp(
                        sharedPrefs,
                        themeSetting,
                        accentColorSetting,
                        sharedText,
                        pendingNavOpenApkManagerApps,
                        pendingNavTargetPackageName,
                        pendingNavOpenAppStoreUpdates
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!text.isNullOrBlank()) {
                sharedText.value = text
            }
        }
        if (intent?.getBooleanExtra("OPEN_APK_MANAGER_APPS", false) == true) {
            pendingNavOpenApkManagerApps.value = true
            pendingNavTargetPackageName.value = intent.getStringExtra("TARGET_PACKAGE_NAME")
        }
        if (intent?.getBooleanExtra("OPEN_APP_STORE_UPDATES", false) == true) {
            pendingNavOpenAppStoreUpdates.value = true
        }
    }
}

@Composable
fun rememberDrawablePainter(drawable: Drawable?): Painter? {
    if (drawable == null) return null
    return remember(drawable) {
        object : Painter() {
            override val intrinsicSize: Size
                get() = if (drawable.intrinsicWidth > 0 && drawable.intrinsicHeight > 0) {
                    Size(drawable.intrinsicWidth.toFloat(), drawable.intrinsicHeight.toFloat())
                } else {
                    Size.Unspecified
                }

            override fun DrawScope.onDraw() {
                val drawWidth = size.width.roundToInt()
                val drawHeight = size.height.roundToInt()
                if (drawWidth > 0 && drawHeight > 0) {
                    drawable.setBounds(0, 0, drawWidth, drawHeight)
                    drawIntoCanvas { canvas ->
                        drawable.draw(canvas.nativeCanvas)
                    }
                }
            }
        }
    }
}

@Composable
fun rememberCachedBitmapPainter(url: String, key: String): Painter? {
    val context = LocalContext.current
    val file = remember(key) { getLocalCachedLogoFile(context, key) }
    var bitmap by remember(key) {
        mutableStateOf(
            if (file.exists() && file.length() > 0L) {
                try { android.graphics.BitmapFactory.decodeFile(file.absolutePath) } catch (e: Exception) { null }
            } else {
                null
            }
        )
    }

    LaunchedEffect(url, key) {
        if (bitmap == null && url.isNotBlank()) {
            withContext(Dispatchers.IO) {
                ensureLogoCached(context, url, key)
                if (file.exists() && file.length() > 0L) {
                    val bmp = try { android.graphics.BitmapFactory.decodeFile(file.absolutePath) } catch (e: Exception) { null }
                    if (bmp != null) {
                        withContext(Dispatchers.Main) {
                            bitmap = bmp
                        }
                    }
                }
            }
        }
    }

    return remember(bitmap) {
        bitmap?.let { BitmapPainter(it.asImageBitmap()) }
    }
}

fun checkIsOnline(context: Context): Boolean {
    return try {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val activeNetwork = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo != null && networkInfo.isConnected
        }
    } catch (e: Exception) {
        true
    }
}

@Composable
fun rememberIsOnline(): Boolean {
    val context = LocalContext.current.applicationContext
    var isOnline by remember { mutableStateOf(checkIsOnline(context)) }

    DisposableEffect(context) {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                isOnline = checkIsOnline(context)
            }

            override fun onLost(network: Network) {
                if (connectivityManager != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val active = connectivityManager.activeNetwork
                    if (active == null || active == network) {
                        isOnline = false
                    } else {
                        isOnline = checkIsOnline(context)
                    }
                } else {
                    isOnline = checkIsOnline(context)
                }
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                if (connectivityManager != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val active = connectivityManager.activeNetwork
                    if (active == null || active == network) {
                        val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        isOnline = hasInternet
                    }
                } else {
                    isOnline = checkIsOnline(context)
                }
            }
        }

        val filter = IntentFilter().apply {
            @Suppress("DEPRECATION")
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
            addAction("android.net.wifi.WIFI_STATE_CHANGED")
            addAction("android.net.wifi.STATE_CHANGE")
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                isOnline = checkIsOnline(context)
            }
        }

        try {
            context.registerReceiver(receiver, filter)
        } catch (e: Exception) {}

        if (connectivityManager != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    connectivityManager.registerDefaultNetworkCallback(callback)
                } else {
                    val builder = NetworkRequest.Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    connectivityManager.registerNetworkCallback(builder.build(), callback)
                }
            } catch (e: Exception) {
                isOnline = checkIsOnline(context)
            }
        }

        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (e: Exception) {}

            if (connectivityManager != null) {
                try {
                    connectivityManager.unregisterNetworkCallback(callback)
                } catch (e: Exception) {}
            }
        }
    }

    return isOnline
}

@Composable
fun OneUiFloatingNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    languageSetting: String,
    modifier: Modifier = Modifier,
    isOnline: Boolean = true
) {
    val items = remember(languageSetting) {
        listOf(
            Triple(0, t("tab_search", languageSetting), Icons.Default.Search),
            Triple(1, t("tab_apk_manager", languageSetting), Icons.Default.Folder),
            Triple(2, t("tab_account", languageSetting), Icons.Default.AccountCircle),
            Triple(3, t("tab_settings", languageSetting), Icons.Default.Settings)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val isDark = MaterialTheme.colorScheme.surface.red < 0.5f
        val navBgColor = if (isDark) Color(0xFF28282E).copy(alpha = 0.50f) else MaterialTheme.colorScheme.surfaceVariant
        val navBorderColor = if (isDark) Color.White.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)

        Surface(
            shape = RoundedCornerShape(30.dp),
            color = navBgColor,
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
            border = BorderStroke(
                width = 1.dp,
                color = navBorderColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (index, label, icon) ->
                    val isSelected = remember(selectedTab) { selectedTab == index }
                    val requiresInternet = index == 0 || index == 2
                    val isDisabled = !isOnline && requiresInternet

                    val itemAlpha by animateFloatAsState(
                        targetValue = if (isDisabled) 0.35f else 1.0f,
                        animationSpec = tween(durationMillis = 400),
                        label = "itemAlpha"
                    )

                    val targetPillBg = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    } else {
                        Color.Transparent
                    }

                    val targetPillBorderColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    } else {
                        Color.Transparent
                    }

                    val targetTextColor = if (isDisabled) {
                        Color.Gray.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }

                    val targetIconColor = if (isDisabled) {
                        Color.Gray.copy(alpha = 0.6f)
                    } else if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    val pillBg by animateColorAsState(targetValue = targetPillBg, animationSpec = tween(400), label = "pillBg")
                    val pillBorderColor by animateColorAsState(targetValue = targetPillBorderColor, animationSpec = tween(400), label = "pillBorderColor")
                    val textColor by animateColorAsState(targetValue = targetTextColor, animationSpec = tween(400), label = "textColor")
                    val iconColor by animateColorAsState(targetValue = targetIconColor, animationSpec = tween(400), label = "iconColor")

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer { alpha = itemAlpha }
                            .clip(RoundedCornerShape(22.dp))
                            .background(pillBg)
                            .border(
                                width = 1.dp,
                                color = pillBorderColor,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable(enabled = !isDisabled) {
                                if (selectedTab != index) {
                                    onTabSelected(index)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = iconColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OpenSourceStoreApp(
    sharedPrefs: SharedPreferences,
    themeSetting: MutableState<String>,
    accentColorSetting: MutableState<String>,
    sharedText: MutableState<String?>,
    navOpenApkManagerApps: MutableState<Boolean>? = null,
    navTargetPackageName: MutableState<String?>? = null,
    navOpenAppStoreUpdates: MutableState<Boolean>? = null
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val isOnline = rememberIsOnline()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var updatesEnabled by remember { mutableStateOf(sharedPrefs.getBoolean("UPDATES_ENABLED", true)) }
    var showUpdateScreen by remember { mutableStateOf<AppRelease?>(null) }
    var releaseChannelSetting by remember { mutableStateOf(sharedPrefs.getString("RELEASE_CHANNEL_SETTING", "Newest") ?: "Newest") }

    LaunchedEffect(isOnline) {
        if (!isOnline && (selectedTab == 0 || selectedTab == 2)) {
            selectedTab = 1
        }
    }

    LaunchedEffect(navOpenApkManagerApps?.value) {
        if (navOpenApkManagerApps?.value == true) {
            selectedTab = 1
        }
    }

    LaunchedEffect(navOpenAppStoreUpdates?.value, updatesEnabled) {
        if (navOpenAppStoreUpdates?.value == true && updatesEnabled) {
            navOpenAppStoreUpdates.value = false
            withContext(Dispatchers.IO) {
                val isCurrentPre = releaseChannelSetting == "Pre-Release" || releaseChannelSetting == "Newest"
                val latest = checkAppUpdate(isCurrentPre)
                withContext(Dispatchers.Main) {
                    showUpdateScreen = latest
                }
            }
        }
    }

    var updateNotificationInterval by remember { mutableIntStateOf(sharedPrefs.getInt("UPDATE_NOTIFICATION_INTERVAL", 0)) }
    var appStoreUpdateNotificationInterval by remember { mutableIntStateOf(sharedPrefs.getInt("APP_STORE_UPDATE_NOTIFICATION_INTERVAL", 0)) }
    var githubToken by rememberSaveable { mutableStateOf(sharedPrefs.getString("GITHUB_TOKEN", "") ?: "") }
    var codebergToken by rememberSaveable { mutableStateOf(sharedPrefs.getString("CODEBERG_TOKEN", "") ?: "") }
    var languageSetting by remember { mutableStateOf(sharedPrefs.getString("LANGUAGE_SETTING", "en") ?: "en") }

    var autoDeleteApk by remember { mutableStateOf(sharedPrefs.getBoolean("AUTO_DELETE_APK", false)) }
    var autoAddApps by remember { mutableStateOf(sharedPrefs.getBoolean("AUTO_ADD_INSTALLED_APPS", true)) }
    var apkListRefreshTrigger by remember { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<OpenSourceApp>>(emptyList()) }
    var searchIsLoading by remember { mutableStateOf(false) }
    var searchStatusMessage by remember { mutableStateOf("") }
    var skippedVersion by remember { mutableStateOf(sharedPrefs.getString("SKIPPED_VERSION", "") ?: "") }

    val activeDownloads = remember { mutableStateMapOf<String, DownloadInfo>() }

    var selectedAppForDetail by remember { mutableStateOf<OpenSourceApp?>(null) }
    var showFullRepoListForUser by remember { mutableStateOf<String?>(null) }
    var fullRepoListPlatform by remember { mutableStateOf("GitHub") }
    var fullRepoListAppsOnly by remember { mutableStateOf(false) }
    var fullRepoListAvatarUrl by remember { mutableStateOf("") }
    var isViewingOwnProfile by remember { mutableStateOf(false) }

    fun performSearch(queryToSearch: String) {
        searchQuery = queryToSearch
        searchIsLoading = true
        searchResults = emptyList()
        scope.launch {
            try {
                if (queryToSearch.startsWith("http")) {
                    val platform = if (queryToSearch.contains("codeberg.org")) "Codeberg" else "GitHub"
                    val domain = if (platform == "GitHub") "github.com/" else "codeberg.org/"
                    val parts = queryToSearch.substringAfter(domain).split("/").filter { it.isNotBlank() }

                    if (parts.size == 1) {
                        val username = parts[0]
                        val avatar = if (platform == "GitHub") "https://github.com/$username.png" else ""
                        fullRepoListPlatform = platform
                        fullRepoListAppsOnly = true
                        fullRepoListAvatarUrl = avatar
                        isViewingOwnProfile = false
                        showFullRepoListForUser = username
                        searchIsLoading = false
                        return@launch
                    }

                    searchStatusMessage = t("status_loading_repo", languageSetting)
                    val app = fetchAppFromUrl(queryToSearch, githubToken, codebergToken)
                    if (app != null) {
                        val releases = fetchReleasesForApp(app, githubToken, codebergToken)
                        if (releases.isNotEmpty()) {
                            selectedAppForDetail = app.copy(preFetchedReleases = releases)
                            searchStatusMessage = ""
                        } else searchStatusMessage = t("status_no_apks", languageSetting)
                    } else searchStatusMessage = t("status_no_project", languageSetting)
                } else {
                    searchStatusMessage = t("status_searching", languageSetting)
                    val results = searchMultiSourceApps(queryToSearch, githubToken, codebergToken)
                    searchResults = results
                    searchStatusMessage = if (results.isEmpty()) t("status_no_apps_found", languageSetting) else ""
                }
            } catch (e: Exception) { searchStatusMessage = t("status_error", languageSetting) } finally { searchIsLoading = false }
        }
    }

    LaunchedEffect(sharedText.value) {
        val text = sharedText.value
        if (text != null) {
            selectedTab = 0
            performSearch(text)
            sharedText.value = null
        }
    }

    LaunchedEffect(Unit) {
        try {
            val file = java.io.File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "update.apk")
            if (file.exists()) file.delete()
        } catch (e: Exception) {}

        val mapping = sharedPrefs.getStringSet("APK_DELETE_MAPPING", emptySet()) ?: emptySet()
        if (mapping.isNotEmpty()) {
            val toRemove = mutableSetOf<String>()
            mapping.forEach { entry ->
                val parts = entry.split("|")
                if (parts.size == 2) {
                    val pkg = parts[0]
                    val path = parts[1]
                    try {
                        context.packageManager.getPackageInfo(pkg, 0)
                        val file = File(path)
                        if (file.exists()) file.delete()
                        toRemove.add(entry)
                    } catch (e: Exception) {}
                }
            }
            if (toRemove.isNotEmpty()) {
                val newMapping = mapping.toMutableSet().apply { removeAll(toRemove) }
                sharedPrefs.edit().putStringSet("APK_DELETE_MAPPING", newMapping).apply()
            }
        }
    }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == Intent.ACTION_PACKAGE_ADDED || intent.action == Intent.ACTION_PACKAGE_REPLACED) {
                    val packageName = intent.data?.schemeSpecificPart ?: return
                    apkListRefreshTrigger++
                    if (autoDeleteApk) {
                        val mapping = sharedPrefs.getStringSet("APK_DELETE_MAPPING", emptySet()) ?: emptySet()
                        val entry = mapping.find { it.startsWith("$packageName|") }
                        if (entry != null) {
                            val path = entry.substringAfter("|")
                            val file = File(path)
                            if (file.exists()) {
                                file.delete()
                                activeDownloads.remove(file.name)
                            }
                            val newMapping = mapping.toMutableSet().apply { remove(entry) }
                            sharedPrefs.edit().putStringSet("APK_DELETE_MAPPING", newMapping).apply()
                        }
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        onDispose { try { context.unregisterReceiver(receiver) } catch (e: Exception) {} }
    }

    LaunchedEffect(updatesEnabled) {
        if (updatesEnabled) {
            val currentVer = try {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.0"
            } catch (e: Exception) { "0.0" }
            val isCurrentPre = currentVer.contains("-")

            val latest = checkAppUpdate(isCurrentPre)
            if (latest != null) {
                if (isNewerVersion(currentVer, latest.version) && latest.version != skippedVersion) {
                    showUpdateScreen = latest
                }
            }
        }
    }

    var selectedRepoForFiles by remember { mutableStateOf<SimpleRepo?>(null) }
    var selectedRepoForPRs by remember { mutableStateOf<SimpleRepo?>(null) }
    var selectedFileForEdit by remember { mutableStateOf<ProjectFile?>(null) }
    var selectedBranch by remember { mutableStateOf<String?>(null) }

    var selectedAppForSourceCode by remember { mutableStateOf<OpenSourceApp?>(null) }
    var selectedFileForView by remember { mutableStateOf<ProjectFile?>(null) }
    var selectedSourceBranch by remember { mutableStateOf<String?>(null) }

    var selectedRepoForReleases by remember { mutableStateOf<SimpleRepo?>(null) }
    var selectedReleaseForEdit by remember { mutableStateOf<FullRelease?>(null) }

    if (showUpdateScreen != null) {
        UpdateScreen(
            currentVersion = try { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.0" } catch (e: Exception) { "0.0" },
            newVersion = showUpdateScreen!!.version,
            changelog = showUpdateScreen!!.body,
            downloadUrl = showUpdateScreen!!.downloadUrl,
            onCancel = {
                skippedVersion = showUpdateScreen!!.version
                sharedPrefs.edit().putString("SKIPPED_VERSION", skippedVersion).apply()
                showUpdateScreen = null
            },
            languageSetting = languageSetting,
            context = context,
            scope = scope
        )
    } else if (selectedAppForSourceCode != null) {
        Box {
            SourceCodeBrowserScreen(app = selectedAppForSourceCode!!, token = if (selectedAppForSourceCode!!.platform == "GitHub") githubToken else codebergToken, onBack = { selectedAppForSourceCode = null; selectedSourceBranch = null }, onFileClick = { if (it.type == "file") selectedFileForView = it }, languageSetting = languageSetting, selectedBranch = selectedSourceBranch, onBranchChange = { selectedSourceBranch = it })
            if (selectedFileForView != null) {
                SourceCodeViewerScreen(app = selectedAppForSourceCode!!, file = selectedFileForView!!, token = if (selectedAppForSourceCode!!.platform == "GitHub") githubToken else codebergToken, onBack = { selectedFileForView = null }, languageSetting = languageSetting, branch = selectedSourceBranch)
            }
        }
    } else if (selectedRepoForFiles != null) {
        Box {
            ProjectFilesScreen(repo = selectedRepoForFiles!!, token = if (fullRepoListPlatform == "GitHub") githubToken else codebergToken, platform = fullRepoListPlatform, onBack = { showFullRepoListForUser = selectedRepoForFiles?.owner; selectedRepoForFiles = null; selectedBranch = null }, onFileClick = { if (it.type == "file") selectedFileForEdit = it }, languageSetting = languageSetting, selectedBranch = selectedBranch, onBranchChange = { selectedBranch = it })
            if (selectedFileForEdit != null) {
                CodeEditorScreen(repo = selectedRepoForFiles!!, file = selectedFileForEdit!!, token = if (fullRepoListPlatform == "GitHub") githubToken else codebergToken, platform = fullRepoListPlatform, onBack = { selectedFileForEdit = null }, languageSetting = languageSetting, branch = selectedBranch)
            }
        }
    } else if (selectedReleaseForEdit != null && selectedRepoForReleases != null) {
        ReleaseEditScreen(repo = selectedRepoForReleases!!, release = selectedReleaseForEdit!!, token = if (fullRepoListPlatform == "GitHub") githubToken else codebergToken, platform = fullRepoListPlatform, onBack = { selectedReleaseForEdit = null }, languageSetting = languageSetting)
    } else if (selectedRepoForReleases != null) {
        ReleasesManagementScreen(repo = selectedRepoForReleases!!, token = if (fullRepoListPlatform == "GitHub") githubToken else codebergToken, platform = fullRepoListPlatform, onBack = { selectedReleaseForEdit = null; selectedRepoForReleases = null }, onReleaseClick = { selectedReleaseForEdit = it }, languageSetting = languageSetting)
    } else if (selectedRepoForPRs != null) {
        PullRequestsScreen(app = OpenSourceApp(id = "${selectedRepoForPRs!!.owner}/${selectedRepoForPRs!!.name}", name = selectedRepoForPRs!!.name, owner = selectedRepoForPRs!!.owner, platform = fullRepoListPlatform, description = selectedRepoForPRs!!.description, repoUrl = selectedRepoForPRs!!.htmlUrl, avatarUrl = ""), githubToken = githubToken, codebergToken = codebergToken, languageSetting = languageSetting, onUserClick = { user, plat, avatar -> showFullRepoListForUser = user; fullRepoListPlatform = plat; fullRepoListAvatarUrl = avatar; fullRepoListAppsOnly = true; isViewingOwnProfile = false; selectedRepoForPRs = null }, onDismiss = { selectedRepoForPRs = null })
    } else if (showFullRepoListForUser != null) {
        FullRepoListScreen(
            owner = showFullRepoListForUser!!,
            title = if (fullRepoListAppsOnly) "${t("by", languageSetting)} $showFullRepoListForUser" else if (isViewingOwnProfile) t("my_repository_editor", languageSetting) else t("my_repositories", languageSetting),
            token = if (fullRepoListPlatform == "GitHub") githubToken else codebergToken,
            platform = fullRepoListPlatform,
            appsOnly = fullRepoListAppsOnly,
            isOwnProfile = isViewingOwnProfile,
            ownerAvatarUrl = fullRepoListAvatarUrl,
            onBack = { showFullRepoListForUser = null },
            onAppSelected = { showFullRepoListForUser = null; selectedAppForDetail = it },
            onRepoSelected = { selectedBranch = it.defaultBranch; selectedRepoForFiles = it },
            onRepoSelectedPR = { selectedRepoForPRs = it },
            onRepoSelectedReleases = { selectedRepoForReleases = it },
            githubToken = githubToken,
            codebergToken = codebergToken,
            languageSetting = languageSetting
        )
    } else if (selectedAppForDetail != null) {
        AppDetailFullScreen(
            app = selectedAppForDetail!!,
            githubToken = githubToken,
            codebergToken = codebergToken,
            onBack = { selectedAppForDetail = null },
            onOwnerClick = { owner, platform, avatar ->
                fullRepoListPlatform = platform
                fullRepoListAppsOnly = true
                fullRepoListAvatarUrl = avatar
                isViewingOwnProfile = false
                showFullRepoListForUser = owner
            },
            languageSetting = languageSetting,
            activeDownloads = activeDownloads,
            globalScope = scope,
            onSourceCodeClick = { app, branch -> selectedSourceBranch = branch; selectedAppForSourceCode = app },
            releaseChannel = releaseChannelSetting
        )
    } else {
        BackHandler(enabled = selectedTab != 0 && isOnline) {
            selectedTab = 0
        }
        BackHandler(enabled = selectedTab == 3 && !isOnline) {
            selectedTab = 1
        }
        Scaffold(
            bottomBar = {
                OneUiFloatingNavigationBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    languageSetting = languageSetting,
                    isOnline = isOnline
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (selectedTab) {
                    0 -> SearchScreen(
                        githubToken = githubToken,
                        codebergToken = codebergToken,
                        onAppSelected = { selectedAppForDetail = it },
                        onUserSelected = { owner, platform, avatar ->
                            fullRepoListPlatform = platform
                            fullRepoListAppsOnly = true
                            fullRepoListAvatarUrl = avatar
                            isViewingOwnProfile = false
                            showFullRepoListForUser = owner
                        },
                        languageSetting = languageSetting,
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        searchResults = searchResults,
                        onSearchResultsChange = { searchResults = it },
                        isLoading = searchIsLoading,
                        onIsLoadingChange = { searchIsLoading = it },
                        statusMessage = searchStatusMessage,
                        onStatusMessageChange = { searchStatusMessage = it },
                        onPerformSearch = { performSearch(it) }
                    )
                    1 -> ApkManagerScreen(
                        githubToken = githubToken,
                        codebergToken = codebergToken,
                        languageSetting = languageSetting,
                        activeDownloads = activeDownloads,
                        globalScope = scope,
                        refreshTrigger = apkListRefreshTrigger,
                        releaseChannel = releaseChannelSetting,
                        initialTargetPackageName = if (navOpenApkManagerApps?.value == true) navTargetPackageName?.value else null,
                        onNavHandled = {
                            navOpenApkManagerApps?.value = false
                            navTargetPackageName?.value = null
                        }
                    )
                    2 -> AccountMultiScreen(githubToken = githubToken, codebergToken = codebergToken, onGithubTokenSaved = { t ->
                        githubToken = t
                        sharedPrefs.edit().putString("GITHUB_TOKEN", t).apply()
                    }, onCodebergTokenSaved = { t -> codebergToken = t; sharedPrefs.edit().putString("CODEBERG_TOKEN", t).apply() }, onUsernameClick = { login, platform -> fullRepoListPlatform = platform; fullRepoListAppsOnly = false; fullRepoListAvatarUrl = ""; isViewingOwnProfile = true; showFullRepoListForUser = login }, languageSetting = languageSetting, onAppSelected = { selectedAppForDetail = it })
                    3 -> SettingsScreen(
                        currentTheme = themeSetting.value,
                        onThemeChange = { themeSetting.value = it; sharedPrefs.edit().putString("THEME_SETTING", it).apply() },
                        currentAccentColor = accentColorSetting.value,
                        onAccentColorChange = { accentColorSetting.value = it; sharedPrefs.edit().putString("ACCENT_COLOR_SETTING", it).apply() },
                        currentLanguage = languageSetting,
                        onLanguageChange = { newLang ->
                            languageSetting = newLang
                            sharedPrefs.edit().putString("LANGUAGE_SETTING", newLang).apply()
                        },
                        updatesEnabled = updatesEnabled,
                        onUpdatesEnabledChange = { updatesEnabled = it; sharedPrefs.edit().putBoolean("UPDATES_ENABLED", it).apply() },
                        autoDeleteApk = autoDeleteApk,
                        onAutoDeleteApkChange = { autoDeleteApk = it; sharedPrefs.edit().putBoolean("AUTO_DELETE_APK", it).apply() },
                        autoAddApps = autoAddApps,
                        onAutoAddAppsChange = { autoAddApps = it; sharedPrefs.edit().putBoolean("AUTO_ADD_INSTALLED_APPS", it).apply() },
                        currentReleaseChannel = releaseChannelSetting,
                        onReleaseChannelChange = {
                            releaseChannelSetting = it
                            sharedPrefs.edit().putString("RELEASE_CHANNEL_SETTING", it).apply()
                        },
                        updateNotificationInterval = updateNotificationInterval,
                        onUpdateNotificationIntervalChange = { interval ->
                            updateNotificationInterval = interval
                            sharedPrefs.edit().putInt("UPDATE_NOTIFICATION_INTERVAL", interval).apply()
                            UpdateCheckScheduler.scheduleUpdateCheck(context, interval)
                        },
                        appStoreUpdateNotificationInterval = appStoreUpdateNotificationInterval,
                        onAppStoreUpdateNotificationIntervalChange = { interval ->
                            appStoreUpdateNotificationInterval = interval
                            sharedPrefs.edit().putInt("APP_STORE_UPDATE_NOTIFICATION_INTERVAL", interval).apply()
                            UpdateCheckScheduler.scheduleStoreUpdateCheck(context, interval)
                        },
                        languageSetting = languageSetting
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    currentTheme: String,
    onThemeChange: (String) -> Unit,
    currentAccentColor: String,
    onAccentColorChange: (String) -> Unit,
    currentLanguage: String,
    onLanguageChange: (String) -> Unit,
    updatesEnabled: Boolean,
    onUpdatesEnabledChange: (Boolean) -> Unit,
    autoDeleteApk: Boolean,
    onAutoDeleteApkChange: (Boolean) -> Unit,
    autoAddApps: Boolean,
    onAutoAddAppsChange: (Boolean) -> Unit,
    currentReleaseChannel: String = "Newest",
    onReleaseChannelChange: (String) -> Unit = {},
    updateNotificationInterval: Int = 0,
    onUpdateNotificationIntervalChange: (Int) -> Unit = {},
    appStoreUpdateNotificationInterval: Int = 0,
    onAppStoreUpdateNotificationIntervalChange: (Int) -> Unit = {},
    languageSetting: String
) {
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAccentDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showAutoDeleteDialog by remember { mutableStateOf(false) }
    var showAutoAddDialog by remember { mutableStateOf(false) }
    var showReleaseChannelDialog by remember { mutableStateOf(false) }
    var showUpdateNotificationDialog by rememberSaveable { mutableStateOf(false) }
    var showStoreUpdateNotificationDialog by rememberSaveable { mutableStateOf(false) }
    var showSetupDialog by rememberSaveable { mutableStateOf(false) }
    var pendingInterval by rememberSaveable { mutableIntStateOf(0) }
    var isConfiguringStoreUpdate by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = selectedCategory != null) {
        selectedCategory = null
    }

    val themeLabel = when(currentTheme) {
        "System" -> t("theme_system", languageSetting)
        "Light" -> t("theme_light", languageSetting)
        "Dark" -> t("theme_dark", languageSetting)
        else -> currentTheme
    }

    val accentLabel = when(currentAccentColor) {
        "Standard" -> t("accent_standard", languageSetting)
        "Blue" -> t("accent_blue", languageSetting)
        "Green" -> t("accent_green", languageSetting)
        "Red" -> t("accent_red", languageSetting)
        "Material3" -> t("accent_material3", languageSetting)
        else -> currentAccentColor
    }

    val releaseChannelLabel = when(currentReleaseChannel) {
        "Newest" -> t("channel_newest", languageSetting)
        "Stable" -> t("channel_stable", languageSetting)
        "Pre-Release" -> t("channel_prerelease", languageSetting)
        else -> currentReleaseChannel
    }

    val langLabel = when {
        currentLanguage == "de" -> "Deutsch"
        currentLanguage == "en" -> "English"
        currentLanguage == "zh" -> "中文"
        currentLanguage.equals("system", ignoreCase = true) -> t("theme_system", languageSetting)
        else -> currentLanguage
    }

    AnimatedContent(
        targetState = selectedCategory,
        transitionSpec = {
            if (targetState != null) {
                slideInHorizontally { width -> width } + fadeIn() togetherWith slideOutHorizontally { width -> -width } + fadeOut()
            } else {
                slideInHorizontally { width -> -width } + fadeIn() togetherWith slideOutHorizontally { width -> width } + fadeOut()
            }
        },
        label = "SettingsCategoryTransition"
    ) { category ->
        if (category == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = t("settings_title", languageSetting),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                SettingsCategoryTile(
                    title = t("category_appearance", languageSetting),
                    icon = Icons.Default.Palette,
                    onClick = { selectedCategory = "appearance" }
                )

                Spacer(modifier = Modifier.height(12.dp))

                SettingsCategoryTile(
                    title = t("category_system", languageSetting),
                    icon = Icons.Default.Settings,
                    onClick = { selectedCategory = "system" }
                )

                Spacer(modifier = Modifier.height(12.dp))

                SettingsCategoryTile(
                    title = t("category_updates", languageSetting),
                    icon = Icons.Default.Update,
                    onClick = { selectedCategory = "updates" }
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 18.dp)
                ) {
                    IconButton(
                        onClick = { selectedCategory = null },
                        modifier = Modifier.offset(x = (-12).dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = t("cancel", languageSetting),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    val categoryTitle = when (category) {
                        "appearance" -> t("category_appearance", languageSetting)
                        "system" -> t("category_system", languageSetting)
                        "updates" -> t("category_updates", languageSetting)
                        else -> ""
                    }

                    Text(
                        text = categoryTitle,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                when (category) {
                    "appearance" -> {
                        SettingsOptionItem(
                            icon = Icons.Default.Palette,
                            title = t("design", languageSetting),
                            value = themeLabel,
                            onClick = { showThemeDialog = true }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsOptionItem(
                            icon = Icons.Default.ColorLens,
                            title = t("accent_color", languageSetting),
                            value = accentLabel,
                            onClick = { showAccentDialog = true }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsOptionItem(
                            icon = Icons.Default.Language,
                            title = t("language", languageSetting),
                            value = langLabel,
                            onClick = { showLanguageDialog = true }
                        )
                    }

                    "system" -> {
                        SettingsOptionItem(
                            icon = Icons.Default.NewReleases,
                            title = t("release_channel", languageSetting),
                            value = releaseChannelLabel,
                            onClick = { showReleaseChannelDialog = true }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsOptionItem(
                            icon = Icons.Default.DeleteSweep,
                            title = t("auto_delete_apk", languageSetting),
                            value = if (autoDeleteApk) t("on", languageSetting) else t("off", languageSetting),
                            onClick = { showAutoDeleteDialog = true }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsOptionItem(
                            icon = Icons.Default.LibraryAdd,
                            title = t("auto_add_apps", languageSetting),
                            value = if (autoAddApps) t("on", languageSetting) else t("off", languageSetting),
                            onClick = { showAutoAddDialog = true }
                        )
                    }

                    "updates" -> {
                        SettingsOptionItem(
                            icon = Icons.Default.Update,
                            title = t("automatic_updates", languageSetting),
                            value = if (updatesEnabled) t("on", languageSetting) else t("off", languageSetting),
                            onClick = { showUpdateDialog = true }
                        )

                        AnimatedVisibility(
                            visible = updatesEnabled,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(12.dp))
                                val storeUpdateNotificationLabel = when (appStoreUpdateNotificationInterval) {
                                    1 -> t("interval_1min", languageSetting)
                                    3 -> t("interval_3min", languageSetting)
                                    5 -> t("interval_5min", languageSetting)
                                    else -> t("interval_off", languageSetting)
                                }
                                SettingsOptionItem(
                                    icon = Icons.Default.Notifications,
                                    title = t("app_store_update_notification", languageSetting),
                                    value = storeUpdateNotificationLabel,
                                    onClick = { showStoreUpdateNotificationDialog = true }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val updateNotificationLabel = when (updateNotificationInterval) {
                            1 -> t("interval_1min", languageSetting)
                            3 -> t("interval_3min", languageSetting)
                            5 -> t("interval_5min", languageSetting)
                            else -> t("interval_off", languageSetting)
                        }

                        SettingsOptionItem(
                            icon = Icons.Default.Notifications,
                            title = t("update_notification", languageSetting),
                            value = updateNotificationLabel,
                            onClick = { showUpdateNotificationDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showAccentDialog) {
        AlertDialog(
            onDismissRequest = { showAccentDialog = false },
            title = { Text(t("accent_color", languageSetting)) },
            text = {
                Column {
                    listOf("Standard", "Material3", "Blue", "Green", "Red").forEach { color ->
                        val colorLabel = when(color) {
                            "Standard" -> t("accent_standard", languageSetting)
                            "Blue" -> t("accent_blue", languageSetting)
                            "Green" -> t("accent_green", languageSetting)
                            "Red" -> t("accent_red", languageSetting)
                            "Material3" -> t("accent_material3", languageSetting)
                            else -> color
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onAccentColorChange(color); showAccentDialog = false }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = currentAccentColor == color, onClick = { onAccentColorChange(color); showAccentDialog = false })
                            Spacer(Modifier.width(12.dp))
                            Text(colorLabel)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text(t("select_design", languageSetting)) },
            text = {
                Column {
                    listOf("System", "Light", "Dark").forEach { theme ->
                        val themeLabel = when(theme) {
                            "System" -> t("theme_system", languageSetting)
                            "Light" -> t("theme_light", languageSetting)
                            "Dark" -> t("theme_dark", languageSetting)
                            else -> theme
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onThemeChange(theme); showThemeDialog = false }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = currentTheme == theme, onClick = { onThemeChange(theme); showThemeDialog = false })
                            Spacer(Modifier.width(12.dp))
                            Text(themeLabel)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(t("select_language", languageSetting)) },
            text = {
                Column {
                    listOf(
                        t("theme_system", languageSetting) to "system",
                        "Deutsch" to "de",
                        "English" to "en",
                        "中文" to "zh"
                    ).forEach { (label, code) ->
                        val isSelected = currentLanguage == code || (code == "system" && currentLanguage.equals("system", ignoreCase = true))
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onLanguageChange(code); showLanguageDialog = false }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { onLanguageChange(code); showLanguageDialog = false })
                            Spacer(Modifier.width(12.dp))
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            title = { Text(t("automatic_updates", languageSetting)) },
            text = {
                Column {
                    listOf(true to t("on", languageSetting), false to t("off", languageSetting)).forEach { (enabled, label) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onUpdatesEnabledChange(enabled); showUpdateDialog = false }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = updatesEnabled == enabled, onClick = { onUpdatesEnabledChange(enabled); showUpdateDialog = false })
                            Spacer(Modifier.width(12.dp))
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showStoreUpdateNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showStoreUpdateNotificationDialog = false },
            title = { Text(t("app_store_update_notification", languageSetting)) },
            text = {
                Column {
                    listOf(
                        0 to t("interval_off", languageSetting),
                        1 to t("interval_1min", languageSetting),
                        3 to t("interval_3min", languageSetting),
                        5 to t("interval_5min", languageSetting)
                    ).forEach { (interval, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showStoreUpdateNotificationDialog = false
                                    if (interval == 0) {
                                        onAppStoreUpdateNotificationIntervalChange(0)
                                    } else {
                                        pendingInterval = interval
                                        isConfiguringStoreUpdate = true
                                        showSetupDialog = true
                                    }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = appStoreUpdateNotificationInterval == interval,
                                onClick = {
                                    showStoreUpdateNotificationDialog = false
                                    if (interval == 0) {
                                        onAppStoreUpdateNotificationIntervalChange(0)
                                    } else {
                                        pendingInterval = interval
                                        isConfiguringStoreUpdate = true
                                        showSetupDialog = true
                                    }
                                }
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showUpdateNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateNotificationDialog = false },
            title = { Text(t("update_notification_interval", languageSetting)) },
            text = {
                Column {
                    listOf(
                        0 to t("interval_off", languageSetting),
                        1 to t("interval_1min", languageSetting),
                        3 to t("interval_3min", languageSetting),
                        5 to t("interval_5min", languageSetting)
                    ).forEach { (interval, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showUpdateNotificationDialog = false
                                    if (interval == 0) {
                                        onUpdateNotificationIntervalChange(0)
                                    } else {
                                        pendingInterval = interval
                                        isConfiguringStoreUpdate = false
                                        showSetupDialog = true
                                    }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = updateNotificationInterval == interval,
                                onClick = {
                                    showUpdateNotificationDialog = false
                                    if (interval == 0) {
                                        onUpdateNotificationIntervalChange(0)
                                    } else {
                                        pendingInterval = interval
                                        isConfiguringStoreUpdate = false
                                        showSetupDialog = true
                                    }
                                }
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showSetupDialog) {
        val context = LocalContext.current
        val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

        var hasNotificationPermission by remember {
            mutableStateOf(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                } else {
                    true
                }
            )
        }

        fun checkBatteryUnrestricted(): Boolean {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            return pm?.isIgnoringBatteryOptimizations(context.packageName) ?: true
        }

        var hasUnrestrictedBattery by remember {
            mutableStateOf(checkBatteryUnrestricted())
        }

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        hasNotificationPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                    }
                    hasUnrestrictedBattery = checkBatteryUnrestricted()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        val notificationLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            hasNotificationPermission = isGranted
        }

        fun cancelSetup() {
            showSetupDialog = false
            if (isConfiguringStoreUpdate) {
                onAppStoreUpdateNotificationIntervalChange(0)
            } else {
                onUpdateNotificationIntervalChange(0)
            }
        }

        AlertDialog(
            onDismissRequest = {
                cancelSetup()
            },
            title = {
                Text(
                    t("setup_title", languageSetting),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (hasNotificationPermission)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    t("setup_step1_title", languageSetting),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (hasNotificationPermission) {
                                        try {
                                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                            }
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        }
                                    } else {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val shouldShowRationale = (context as? ComponentActivity)?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) ?: false
                                            if (!shouldShowRationale) {
                                                try {
                                                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                                    }
                                                    context.startActivity(intent)
                                                } catch (e: Exception) {
                                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                        data = Uri.parse("package:${context.packageName}")
                                                    }
                                                    context.startActivity(intent)
                                                }
                                            } else {
                                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        } else {
                                            hasNotificationPermission = true
                                        }
                                    }
                                },
                                colors = if (hasNotificationPermission)
                                    ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                else
                                    ButtonDefaults.buttonColors(),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (hasNotificationPermission) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(t("setup_btn_manage", languageSetting), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text(t("setup_step1_btn", languageSetting), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (hasUnrestrictedBattery)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    t("setup_step2_title", languageSetting),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (hasUnrestrictedBattery) {
                                        try {
                                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                        }
                                    } else {
                                        try {
                                            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        }
                                    }
                                },
                                colors = if (hasUnrestrictedBattery)
                                    ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                else
                                    ButtonDefaults.buttonColors(),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (hasUnrestrictedBattery) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(t("setup_btn_manage", languageSetting), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text(t("setup_step2_btn", languageSetting), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (hasNotificationPermission && hasUnrestrictedBattery) {
                    Button(
                        onClick = {
                            if (isConfiguringStoreUpdate) {
                                onAppStoreUpdateNotificationIntervalChange(pendingInterval)
                            } else {
                                onUpdateNotificationIntervalChange(pendingInterval)
                            }
                            showSetupDialog = false
                        }
                    ) {
                        Text(t("setup_confirm", languageSetting))
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { cancelSetup() }
                ) {
                    Text(t("cancel", languageSetting))
                }
            }
        )
    }

    if (showAutoDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showAutoDeleteDialog = false },
            title = { Text(t("auto_delete_apk", languageSetting)) },
            text = {
                Column {
                    listOf(true, false).forEach { enabled ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onAutoDeleteApkChange(enabled); showAutoDeleteDialog = false }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = autoDeleteApk == enabled, onClick = { onAutoDeleteApkChange(enabled); showAutoDeleteDialog = false })
                            Spacer(Modifier.width(12.dp))
                            Text(if (enabled) t("on", languageSetting) else t("off", languageSetting))
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showAutoAddDialog) {
        AlertDialog(
            onDismissRequest = { showAutoAddDialog = false },
            title = { Text(t("auto_add_apps", languageSetting)) },
            text = {
                Column {
                    listOf(true, false).forEach { enabled ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onAutoAddAppsChange(enabled); showAutoAddDialog = false }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = autoAddApps == enabled, onClick = { onAutoAddAppsChange(enabled); showAutoAddDialog = false })
                            Spacer(Modifier.width(12.dp))
                            Text(if (enabled) t("on", languageSetting) else t("off", languageSetting))
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showReleaseChannelDialog) {
        AlertDialog(
            onDismissRequest = { showReleaseChannelDialog = false },
            title = { Text(t("release_channel", languageSetting)) },
            text = {
                Column {
                    listOf("Newest", "Stable", "Pre-Release").forEach { channel ->
                        val label = when(channel) {
                            "Newest" -> t("channel_newest", languageSetting)
                            "Stable" -> t("channel_stable", languageSetting)
                            "Pre-Release" -> t("channel_prerelease", languageSetting)
                            else -> channel
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onReleaseChannelChange(channel); showReleaseChannelDialog = false }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = currentReleaseChannel == channel, onClick = { onReleaseChannelChange(channel); showReleaseChannelDialog = false })
                            Spacer(Modifier.width(12.dp))
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
fun SettingsCategoryTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(60.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(60.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 12.dp, bottomEnd = 12.dp))
                    .background(color = MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }
    }
}

@Composable
fun SettingsOptionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(60.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Text(
                text = value,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun AccountMultiScreen(githubToken: String, codebergToken: String, onGithubTokenSaved: (String) -> Unit, onCodebergTokenSaved: (String) -> Unit, onUsernameClick: (String, String) -> Unit, languageSetting: String, onAppSelected: (OpenSourceApp) -> Unit) {
    val ghPainter = rememberCachedBitmapPainter("https://github.com/fluidicon.png", "github_logo")
    val cbPainter = rememberCachedBitmapPainter("https://codeberg.org/assets/img/logo.png", "codeberg_logo")

    var selectedPlatform by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp).height(48.dp), horizontalArrangement = Arrangement.Center) {
            val ghSelected = selectedPlatform == 0
            Surface(modifier = Modifier.weight(1f).fillMaxHeight(), shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp), color = if (ghSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, onClick = { selectedPlatform = 0 }) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    if (ghPainter != null) {
                        androidx.compose.foundation.Image(painter = ghPainter, contentDescription = null, modifier = Modifier.size(20.dp).clip(CircleShape))
                    } else {
                        AsyncImage(model = "https://github.com/fluidicon.png", contentDescription = null, modifier = Modifier.size(20.dp).clip(CircleShape))
                    }
                    Spacer(modifier = Modifier.width(8.dp)); Text("GitHub", fontWeight = FontWeight.Bold, color = if (ghSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                }
            }
            Surface(modifier = Modifier.weight(1f).fillMaxHeight(), shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp), color = if (!ghSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, onClick = { selectedPlatform = 1 }) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    if (cbPainter != null) {
                        androidx.compose.foundation.Image(painter = cbPainter, contentDescription = null, modifier = Modifier.size(20.dp).clip(CircleShape))
                    } else {
                        AsyncImage(model = "https://codeberg.org/assets/img/logo.png", contentDescription = null, modifier = Modifier.size(20.dp).clip(CircleShape))
                    }
                    Spacer(modifier = Modifier.width(8.dp)); Text("Codeberg", fontWeight = FontWeight.Bold, color = if (!ghSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            if (selectedPlatform == 0) {
                AccountScreenDetails(token = githubToken, platformName = "GitHub", onTokenSaved = onGithubTokenSaved, fetchProfile = { fetchGitHubProfile(it) }, fetchRepos = { fetchUserRepos(it, "https://api.github.com/user/repos") }, fetchStarred = { fetchUserRepos(it, "https://api.github.com/user/starred") }, updateProfile = { t, n, b -> updateGitHubProfile(t, n, b) }, onUsernameClick = onUsernameClick, languageSetting = languageSetting, onAppSelected = onAppSelected)
            } else {
                AccountScreenDetails(token = codebergToken, platformName = "Codeberg", onTokenSaved = onCodebergTokenSaved, fetchProfile = { fetchCodebergProfile(it) }, fetchRepos = { fetchUserRepos(it, "https://codeberg.org/api/v1/user/repos") }, fetchStarred = { fetchUserRepos(it, "https://codeberg.org/api/v1/user/starred") }, updateProfile = { t, n, b -> updateCodebergProfile(t, n, b) }, onUsernameClick = onUsernameClick, languageSetting = languageSetting, onAppSelected = onAppSelected)
            }
        }
    }
}

@Composable
fun AccountScreenDetails(token: String, platformName: String, onTokenSaved: (String) -> Unit, fetchProfile: suspend (String) -> UserProfile?, fetchRepos: suspend (String) -> List<SimpleRepo>, fetchStarred: suspend (String) -> List<SimpleRepo>, updateProfile: suspend (String, String, String) -> Boolean, onUsernameClick: (String, String) -> Unit, languageSetting: String, onAppSelected: (OpenSourceApp) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tokenInput by remember { mutableStateOf(token) }
    var userProfile by remember { mutableStateOf<UserProfile?>(null) }
    var ownRepos by remember { mutableStateOf<List<SimpleRepo>>(emptyList()) }
    var starredRepos by remember { mutableStateOf<List<SimpleRepo>>(emptyList()) }
    val repoReleases = remember { mutableStateMapOf<String, List<AppRelease>>() }
    var isCheckingToken by remember { mutableStateOf(token.isNotBlank()) }
    var isEditingToken by remember { mutableStateOf(token.isBlank()) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var editNameInput by remember { mutableStateOf("") }
    var editBioInput by remember { mutableStateOf("") }

    var showTutorialDialog by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    val userAvatarKey = remember(userProfile?.login, platformName) { "user_avatar_${platformName}_${userProfile?.login ?: "guest"}" }
    val userAvatarFile = remember(userAvatarKey) { getLocalCachedLogoFile(context, userAvatarKey) }
    LaunchedEffect(userProfile?.avatarUrl) {
        val url = userProfile?.avatarUrl
        if (!url.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                ensureLogoCached(context, url, userAvatarKey)
            }
        }
    }
    val userAvatarModel: Any = if (userAvatarFile.exists()) userAvatarFile else (userProfile?.avatarUrl ?: "")

    LaunchedEffect(token) {
        if (token.isNotBlank()) {
            isCheckingToken = true; isEditingToken = false
            val profile = fetchProfile(token)
            if (profile != null) {
                userProfile = profile
                ownRepos = fetchRepos(token)
                starredRepos = fetchStarred(token)

                (ownRepos.take(5) + starredRepos.take(5)).forEach { repo ->
                    launch {
                        val rels = fetchReleasesForApp(OpenSourceApp(id = "${repo.owner}/${repo.name}", name = repo.name, owner = repo.owner, platform = platformName, description = repo.description, repoUrl = repo.htmlUrl, avatarUrl = repo.avatarUrl), if(platformName == "GitHub") token else "", if(platformName == "Codeberg") token else "")
                        repoReleases[repo.htmlUrl] = rels
                    }
                }
            } else { userProfile = null; isEditingToken = true }
            isCheckingToken = false
        } else { userProfile = null; isEditingToken = true; isCheckingToken = false }
    }
    if (showEditProfileDialog && userProfile != null) {
        AlertDialog(onDismissRequest = { showEditProfileDialog = false }, title = { Text("$platformName ${t("profile_edit_title", languageSetting)}") }, text = { Column { OutlinedTextField(value = editNameInput, onValueChange = { editNameInput = it }, label = { Text(t("display_name", languageSetting)) }); Spacer(modifier = Modifier.height(8.dp)); OutlinedTextField(value = editBioInput, onValueChange = { editBioInput = it }, label = { Text(t("bio", languageSetting)) }, maxLines = 3) } }, confirmButton = { Button(onClick = { scope.launch { val success = updateProfile(token, editNameInput, editBioInput); if (success) userProfile = userProfile?.copy(name = editNameInput, bio = editBioInput); showEditProfileDialog = false } }) { Text(t("save", languageSetting)) } }, dismissButton = { TextButton(onClick = { showEditProfileDialog = false }) { Text(t("cancel", languageSetting)) } })
    }

    if (isCheckingToken) { Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant) } }
    else if (userProfile != null && !isEditingToken) {
        val avatarPainter = rememberCachedBitmapPainter(userProfile?.avatarUrl ?: "", userAvatarKey)
        LazyColumn(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                if (avatarPainter != null) {
                    androidx.compose.foundation.Image(painter = avatarPainter, contentDescription = "Avatar", modifier = Modifier.size(100.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                } else if (!userProfile?.avatarUrl.isNullOrBlank()) {
                    AsyncImage(model = userProfile!!.avatarUrl, contentDescription = "Avatar", modifier = Modifier.size(100.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                } else {
                    Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(60.dp), tint = Color.Gray)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
                    Text(userProfile!!.name.ifBlank { userProfile!!.login }, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { editNameInput = userProfile!!.name.ifBlank { userProfile!!.login }; editBioInput = userProfile!!.bio; showEditProfileDialog = true }.padding(horizontal = 4.dp))
                    Text("@${userProfile!!.login}", color = MaterialTheme.colorScheme.primary, fontSize = 16.sp, modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { onUsernameClick(userProfile!!.login, platformName) }.padding(horizontal = 4.dp))
                    if (userProfile!!.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = userProfile!!.bio,
                            fontSize = 14.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    editNameInput = userProfile!!.name.ifBlank { userProfile!!.login }
                                    editBioInput = userProfile!!.bio
                                    showEditProfileDialog = true
                                }
                                .padding(horizontal = 4.dp)
                        )
                    }
                    Text("✏️ ${t("tap_to_edit", languageSetting)}", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                }
                Spacer(modifier = Modifier.height(16.dp)); OutlinedButton(onClick = { isEditingToken = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp)); Spacer(modifier = Modifier.width(8.dp)); Text(t("change_token", languageSetting)) }; Spacer(modifier = Modifier.height(24.dp))
            }
            if (ownRepos.isNotEmpty()) {
                item { Text(t("my_repositories", languageSetting), fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) }
                items(ownRepos) { repo ->
                    RepoCard(repo, languageSetting = languageSetting) {
                        onAppSelected(OpenSourceApp(id = "${repo.owner}/${repo.name}", name = repo.name, owner = repo.owner, platform = platformName, description = repo.description, repoUrl = repo.htmlUrl, avatarUrl = repo.avatarUrl, preFetchedReleases = repoReleases[repo.htmlUrl]))
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
            if (starredRepos.isNotEmpty()) {
                item { Text(t("starred", languageSetting), fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) }
                items(starredRepos) { repo ->
                    RepoCard(repo, languageSetting = languageSetting) {
                        onAppSelected(OpenSourceApp(id = "${repo.owner}/${repo.name}", name = repo.name, owner = repo.owner, platform = platformName, description = repo.description, repoUrl = repo.htmlUrl, avatarUrl = repo.avatarUrl, preFetchedReleases = repoReleases[repo.htmlUrl]))
                    }
                }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.Lock, null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.primary); Spacer(modifier = Modifier.height(16.dp)); Text("$platformName ${t("login_title", languageSetting)}", fontSize = 24.sp, fontWeight = FontWeight.Bold); Spacer(modifier = Modifier.height(16.dp));
            OutlinedTextField(value = tokenInput, onValueChange = { tokenInput = it }, label = { Text(t("personal_access_token", languageSetting)) }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation());
            if (platformName == "GitHub" || platformName == "Codeberg") {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { showTutorialDialog = true }, modifier = Modifier.align(Alignment.End)) { Icon(Icons.Default.Info, null, modifier = Modifier.size(18.dp)); Spacer(modifier = Modifier.width(8.dp)); Text(t("tutorial", languageSetting)) }
            }
            Spacer(modifier = Modifier.height(16.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { if (token.isNotBlank()) OutlinedButton(onClick = { isEditingToken = false; tokenInput = token }, modifier = Modifier.weight(1f)) { Text(t("cancel", languageSetting)) }; Button(onClick = { onTokenSaved(tokenInput) }, modifier = Modifier.weight(1f)) { Text(t("save", languageSetting)) } }
        }
    }

    if (showTutorialDialog) {
        AlertDialog(
            onDismissRequest = { showTutorialDialog = false },
            title = { Text(t(if (platformName == "GitHub") "github_tutorial_title" else "codeberg_tutorial_title", languageSetting), fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    val prefix = if (platformName == "GitHub") "github" else "codeberg"
                    val url = if (platformName == "GitHub") "https://github.com/settings/tokens" else "https://codeberg.org/user/settings/applications"

                    val step1Full = t("${prefix}_tutorial_step1", languageSetting)
                    val annotatedStep1 = buildAnnotatedString {
                        val parts = step1Full.split(url)
                        if (parts.size > 1) {
                            append(parts[0])
                            withStyle(style = SpanStyle(color = Color(0xFF2196F3))) { append(url) }
                            append(parts[1])
                        } else { append(step1Full) }
                    }
                    Text(annotatedStep1, modifier = Modifier.clickable { uriHandler.openUri(url) }, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(t("${prefix}_tutorial_step2", languageSetting))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(t("${prefix}_tutorial_step3", languageSetting))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(t("${prefix}_tutorial_step4", languageSetting))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(t("${prefix}_tutorial_step5", languageSetting))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(t("${prefix}_tutorial_step6", languageSetting))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(t("${prefix}_tutorial_step7", languageSetting))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(t("${prefix}_tutorial_step8", languageSetting))
                }
            },
            confirmButton = { Button(onClick = { showTutorialDialog = false }) { Text("OK") } }
        )
    }
}

@Composable
fun RepoCard(repo: SimpleRepo, languageSetting: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(repo.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp)); Spacer(modifier = Modifier.width(4.dp)); Text("${repo.stars}", fontSize = 14.sp) }
            }
            Text("${t("by", languageSetting)} ${repo.owner}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun SearchScreen(githubToken: String, codebergToken: String, onAppSelected: (OpenSourceApp) -> Unit, onUserSelected: (String, String, String) -> Unit, languageSetting: String, query: String, onQueryChange: (String) -> Unit, searchResults: List<OpenSourceApp>, onSearchResultsChange: (List<OpenSourceApp>) -> Unit, isLoading: Boolean, onIsLoadingChange: (Boolean) -> Unit, statusMessage: String, onStatusMessageChange: (String) -> Unit, onPerformSearch: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(t("search_title", languageSetting), fontSize = 22.sp, fontWeight = FontWeight.Bold); Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { onQueryChange(it) },
            placeholder = { Text(t("search_hint", languageSetting)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = { if (query.isNotBlank()) onPerformSearch(query) }) {
                    Icon(Icons.Default.Search, null)
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ); Spacer(modifier = Modifier.height(16.dp))
        if (isLoading) Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant) }
        else if (statusMessage.isNotEmpty()) Text(statusMessage, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) { items(searchResults, key = { it.id }) { app -> AppCard(app = app, onClick = { onAppSelected(app) }) } }
    }
}

@Composable
fun AppCard(app: OpenSourceApp, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = app.avatarUrl, contentDescription = "Logo", contentScale = ContentScale.Crop, modifier = Modifier.size(50.dp).clip(CircleShape))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(app.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1, modifier = Modifier.weight(1f)); Text(app.platform, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp)) }
                Spacer(modifier = Modifier.height(4.dp)); Text(app.description, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun ImageZoomScreen(imageUrl: String, onDismiss: () -> Unit) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var showControls by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            val maxWidthPx = constraints.maxWidth.toFloat()
            val maxHeightPx = constraints.maxHeight.toFloat()

            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { showControls = !showControls }
                        )
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val prevScale = scale
                            scale = (scale * zoom).coerceIn(1f, 5f)

                            if (zoom != 1f && scale > 1.05f) {
                                showControls = false
                            }
                            if (scale <= 1.01f && prevScale > 1.01f) {
                                showControls = true
                            }

                            if (scale > 1f) {
                                val maxX = (maxWidthPx * (scale - 1)) / 2
                                val maxY = (maxHeightPx * (scale - 1)) / 2
                                offset = Offset(
                                    (offset.x + pan.x).coerceIn(-maxX, maxX),
                                    (offset.y + pan.y).coerceIn(-maxY, maxY)
                                )
                            } else {
                                offset = Offset.Zero
                            }
                        }
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    ),
                contentScale = ContentScale.Fit
            )
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn(animationSpec = tween(200)),
                exit = fadeOut(animationSpec = tween(200)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                IconButton(
                    onClick = onDismiss
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailFullScreen(
    app: OpenSourceApp,
    githubToken: String,
    codebergToken: String,
    onBack: () -> Unit,
    onOwnerClick: (String, String, String) -> Unit,
    languageSetting: String,
    activeDownloads: MutableMap<String, DownloadInfo>,
    globalScope: CoroutineScope,
    onSourceCodeClick: (OpenSourceApp, String?) -> Unit,
    releaseChannel: String = "Newest"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val scrollState = rememberScrollState()
    var releases by remember { mutableStateOf<List<AppRelease>?>(null) }
    var selectedRelease by remember { mutableStateOf<AppRelease?>(null) }
    var showVersionSheet by remember { mutableStateOf(false) }
    var showAssetSheet by remember { mutableStateOf(false) }

    var showIssues by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var showImageZoom by remember { mutableStateOf(false) }

    var isStarred by remember { mutableStateOf(false) }
    var isTogglingStar by remember { mutableStateOf(false) }
    var isInitialLoading by remember { mutableStateOf(true) }

    LaunchedEffect(app) {
        isInitialLoading = true
        val token = if (app.platform == "GitHub") githubToken else codebergToken
        coroutineScope {
            val starJob = launch {
                if (token.isNotBlank()) {
                    isStarred = checkRepoStarred(token, app.owner, app.name, app.platform)
                }
            }
            val releasesJob = launch {
                if (app.preFetchedReleases != null) {
                    releases = app.preFetchedReleases
                    val latestVer = selectReleaseByChannel(app.preFetchedReleases, releaseChannel)?.version
                    selectedRelease = if (latestVer != null) selectBestAssetForDevice(app.preFetchedReleases.filter { it.version == latestVer }) else null
                } else {
                    val fetched = fetchReleasesForApp(app, githubToken, codebergToken)
                    releases = fetched
                    val latestVer = selectReleaseByChannel(fetched, releaseChannel)?.version
                    selectedRelease = if (latestVer != null) selectBestAssetForDevice(fetched.filter { it.version == latestVer }) else null
                }
            }
            starJob.join()
            releasesJob.join()
        }
        isInitialLoading = false
    }

    val expectedFileName = if (selectedRelease != null) "${app.platform}_${app.owner}_${app.name}_${selectedRelease!!.version}_${selectedRelease!!.assetName}" else ""
    val targetFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), expectedFileName)

    val downloadState = activeDownloads[expectedFileName] ?: DownloadInfo()
    var isDownloadedLocal by remember { mutableStateOf(false) }

    LaunchedEffect(selectedRelease, downloadState.isDownloaded) {
        if(expectedFileName.isNotEmpty()) isDownloadedLocal = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), expectedFileName).exists()
    }

    BackHandler {
        if (showVersionSheet) showVersionSheet = false
        else if (showAssetSheet) showAssetSheet = false
        else onBack()
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(topBar = { TopAppBar(title = { Text(app.name) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, t("cancel", languageSetting)) } }, actions = {
            IconButton(onClick = { onSourceCodeClick(app, null) }) { Icon(Icons.Default.Code, t("source_code", languageSetting)) }
            IconButton(onClick = { showStats = true }) { Icon(Icons.Default.Info, null) }
            IconButton(onClick = { showIssues = true }) { Icon(Icons.Default.BugReport, null) }
        }) }) { padding ->
            if (isInitialLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                }
            } else {
                Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp, vertical = 16.dp)) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState), horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(model = app.avatarUrl, contentDescription = "Logo", contentScale = ContentScale.Crop, modifier = Modifier.size(120.dp).clip(CircleShape).clickable { showImageZoom = true })
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = app.name, fontWeight = FontWeight.Bold, fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            val token = if (app.platform == "GitHub") githubToken else codebergToken
                            if (token.isNotBlank()) {
                                IconButton(onClick = {
                                    scope.launch {
                                        isTogglingStar = true
                                        val success = toggleRepoStar(token, app.owner, app.name, app.platform, isStarred)
                                        if (success) isStarred = !isStarred
                                        isTogglingStar = false
                                    }
                                }, modifier = Modifier.size(32.dp), enabled = !isTogglingStar) {
                                    if (isTogglingStar) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.5.dp, strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                                    } else {
                                        Icon(
                                            imageVector = if (isStarred) Icons.Default.Star else Icons.Outlined.StarBorder,
                                            contentDescription = "Star",
                                            tint = if (isStarred) Color(0xFFFFD700) else Color.Gray,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${t("by", languageSetting)} ${app.owner}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { onOwnerClick(app.owner, app.platform, app.avatarUrl) }
                                    .padding(4.dp)
                            )
                            Text(text = " • ", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = app.platform,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { uriHandler.openUri(app.repoUrl) }
                                    .padding(4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp)); Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) { Column(modifier = Modifier.padding(16.dp)) { Text(t("description", languageSetting), fontWeight = FontWeight.Bold, fontSize = 16.sp); Spacer(modifier = Modifier.height(8.dp)); Text(app.description, fontSize = 14.sp) } }

                        Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                            if (releases.isNullOrEmpty() || selectedRelease == null) Text(t("no_releases", languageSetting), color = Color.Red, modifier = Modifier.padding(16.dp))
                        else {
                            val currentAssets = releases!!.filter { it.version == selectedRelease!!.version }

                            OutlinedButton(onClick = { showVersionSheet = true }, modifier = Modifier.fillMaxWidth().wrapContentHeight(), contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp)) { Text("${selectedRelease!!.version} (${if(selectedRelease!!.isPreRelease) t("pre_release", languageSetting) else t("stable_release", languageSetting)})", fontSize = 16.sp, textAlign = TextAlign.Center) }

                            if (currentAssets.size > 1) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(onClick = { showAssetSheet = true }, modifier = Modifier.fillMaxWidth().wrapContentHeight(), contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp)) {
                                    Text(selectedRelease!!.assetName, fontSize = 16.sp, textAlign = TextAlign.Center)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (downloadState.isDownloading) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(36.dp), strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                                    Text(downloadState.progress, fontSize = 14.sp)
                                }
                            }

                            if (isDownloadedLocal && !downloadState.isDownloading) {
                                Button(onClick = { installApk(context, targetFile) }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) { Icon(Icons.Default.Check, null); Spacer(modifier = Modifier.width(8.dp)); Text(t("already_downloaded", languageSetting), fontSize = 16.sp) }
                            } else {
                                Button(
                                    onClick = {
                                        activeDownloads[expectedFileName] = DownloadInfo(isDownloading = true)
                                        globalScope.launch {
                                            val file = downloadApk(context, expectedFileName, selectedRelease!!.downloadUrl, githubToken, languageSetting) {
                                                activeDownloads[expectedFileName] = DownloadInfo(progress = it, isDownloading = true)
                                            }
                                            activeDownloads[expectedFileName] = DownloadInfo(isDownloaded = file != null, isDownloading = false)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    enabled = !downloadState.isDownloading
                                ) {
                                    Icon(Icons.Default.Download, null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (downloadState.isDownloading) t("downloading", languageSetting) else t("download_apk", languageSetting), fontSize = 18.sp)
                                }
                            }

                            if (selectedRelease!!.body.isNotBlank()) {
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(t("changelog", languageSetting), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
                                    MarkdownBody(text = selectedRelease!!.body, languageSetting = languageSetting, modifier = Modifier.padding(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

        CustomMenuOverlay(visible = showVersionSheet, onDismiss = { showVersionSheet = false }, title = t("select_version", languageSetting)) {
            if (releases != null) {
                LazyColumn(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp)) {
                    val uniqueReleases = releases!!.distinctBy { it.version }
                    val (stable, pre) = uniqueReleases.partition { !it.isPreRelease }
                    if (stable.isNotEmpty()) {
                        item { Text(t("stable_releases_header", languageSetting), color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 4.dp)) }
                        items(stable) { item -> VersionItem(item, item.version == selectedRelease?.version) { val assetsForVer = releases!!.filter { asset -> asset.version == item.version }; selectedRelease = selectBestAssetForDevice(assetsForVer); showVersionSheet = false } }
                    }
                    if (pre.isNotEmpty()) {
                        item { Spacer(modifier = Modifier.height(12.dp)); Text(t("pre_releases_header", languageSetting), color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)) }
                        items(pre) { item -> VersionItem(item, item.version == selectedRelease?.version) { val assetsForVer = releases!!.filter { asset -> asset.version == item.version }; selectedRelease = selectBestAssetForDevice(assetsForVer); showVersionSheet = false } }
                    }
                }
            }
        }

        CustomMenuOverlay(visible = showAssetSheet, onDismiss = { showAssetSheet = false }, title = t("select_asset", languageSetting)) {
            if (releases != null && selectedRelease != null) {
                LazyColumn(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp)) {
                    val currentAssets = releases!!.filter { it.version == selectedRelease!!.version }
                    items(currentAssets) { asset ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedRelease = asset; showAssetSheet = false },
                            color = if (asset.downloadUrl == selectedRelease?.downloadUrl) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent,
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(asset.assetName, fontWeight = if (asset.downloadUrl == selectedRelease?.downloadUrl) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }
        }

        if (showIssues) {
            IssuesScreen(
                app = app,
                githubToken = githubToken,
                codebergToken = codebergToken,
                languageSetting = languageSetting,
                onUserClick = { user, platform, avatar ->
                    onOwnerClick(user, platform, avatar)
                },
                onDismiss = { showIssues = false }
            )
        }

        if (showStats) {
            RepoStatsScreen(
                app = app,
                githubToken = githubToken,
                codebergToken = codebergToken,
                languageSetting = languageSetting,
                onDismiss = { showStats = false }
            )
        }
    }
    if (showImageZoom) {
        ImageZoomScreen(imageUrl = app.avatarUrl, onDismiss = { showImageZoom = false })
    }
}

@Composable
fun CustomMenuOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    content: @Composable () -> Unit
) {
    val visibleState = remember { MutableTransitionState(false) }
    visibleState.targetState = visible

    var dragOffset by remember { mutableStateOf(0f) }
    val animatedOffset by animateFloatAsState(
        targetValue = dragOffset,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
        label = "drag"
    )

    val scrimAlpha by animateFloatAsState(
        targetValue = if (visibleState.targetState) 0.6f else 0f,
        animationSpec = tween(300),
        label = "scrim"
    )

    LaunchedEffect(visible) {
        if (visible) dragOffset = 0f
    }

    if (visibleState.targetState || visibleState.currentState || scrimAlpha > 0f) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = scrimAlpha))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )

            AnimatedVisibility(
                visibleState = visibleState,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(animationSpec = tween(300)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
                ) + fadeOut(animationSpec = tween(300)),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(0, (animatedOffset.roundToInt() + dragOffset.roundToInt()).coerceAtLeast(0)) }
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    if (dragOffset > 200f) onDismiss()
                                    else dragOffset = 0f
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffset = (dragOffset + dragAmount).coerceAtLeast(0f)
                                }
                            )
                        }
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 12.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(vertical = 14.dp)
                                .width(36.dp)
                                .height(5.dp)
                                .background(Color.Gray.copy(alpha = 0.3f), CircleShape)
                                .align(Alignment.CenterHorizontally)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                        )
                        Box(modifier = Modifier.padding(top = 4.dp)) {
                            content()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VersionItem(release: AppRelease, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = release.version,
                fontSize = 16.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApkManagerScreen(
    githubToken: String,
    codebergToken: String,
    languageSetting: String,
    activeDownloads: MutableMap<String, DownloadInfo>,
    globalScope: CoroutineScope,
    refreshTrigger: Int,
    releaseChannel: String = "Newest",
    initialTargetPackageName: String? = null,
    onNavHandled: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    val expandedRepoKeys = remember { mutableStateMapOf<String, Boolean>() }

    val initialFiles = remember {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        dir?.listFiles { _, name -> name.endsWith(".apk") && name != "update.apk" }?.toList() ?: emptyList()
    }
    var downloadedFiles by remember { mutableStateOf<List<java.io.File>>(initialFiles) }
    var installedApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    val appUpdatesMap = remember { mutableStateMapOf<String, Boolean>() }
    var hasLoadedFiles by remember { mutableStateOf(initialFiles.isNotEmpty()) }
    var hasLoadedApps by remember { mutableStateOf(false) }

    var selectedFileForDialog by remember { mutableStateOf<java.io.File?>(null) }
    var selectedAppForDialog by remember { mutableStateOf<InstalledApp?>(null) }

    var isRepairingLocal by remember { mutableStateOf(false) }
    var repairProgressLocal by remember { mutableStateOf("") }
    var currentFileValid by remember { mutableStateOf(true) }
    var showUpdatePanel by remember { mutableStateOf<java.io.File?>(null) }
    var showAppUpdatePanel by remember { mutableStateOf<InstalledApp?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(initialTargetPackageName, installedApps) {
        if (!initialTargetPackageName.isNullOrEmpty()) {
            selectedSubTab = 1
            val matchingApp = installedApps.find { it.packageName == initialTargetPackageName }
            if (matchingApp != null) {
                showAppUpdatePanel = matchingApp
                onNavHandled()
            } else {
                val pm = context.packageManager
                val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val mapping = prefs.getStringSet("INSTALLED_APPS_META", emptySet()) ?: emptySet()
                val metaEntry = mapping.find { it.startsWith("$initialTargetPackageName|") }
                if (metaEntry != null) {
                    val parts = metaEntry.split("|")
                    if (parts.size in 4..5) {
                        val pkg = parts[0]
                        val platform = parts[1]
                        val owner = parts[2]
                        val appName = parts[3]
                        try {
                            val info = pm.getPackageInfo(pkg, 0)
                            val label = info.applicationInfo?.loadLabel(pm)?.toString() ?: pkg
                            val version = info.versionName ?: ""
                            val icon = info.applicationInfo?.loadIcon(pm)
                            showAppUpdatePanel = InstalledApp(pkg, label, version, icon, platform, owner, appName)
                            onNavHandled()
                        } catch (e: Exception) {
                        }
                    }
                }
            }
        } else if (initialTargetPackageName != null && initialTargetPackageName.isEmpty()) {
            selectedSubTab = 1
            onNavHandled()
        }
    }

    suspend fun refreshFiles() = withContext(Dispatchers.IO) {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        val files = dir?.listFiles { _, name -> name.endsWith(".apk") && name != "update.apk" }?.toList() ?: emptyList()
        withContext(Dispatchers.Main) {
            downloadedFiles = files
            hasLoadedFiles = true
        }
    }

    suspend fun refreshInstalledApps() = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val mapping = prefs.getStringSet("INSTALLED_APPS_META", emptySet()) ?: emptySet()
        val appList = mutableListOf<InstalledApp>()

        mapping.forEach { entry ->
            val parts = entry.split("|")
            if (parts.size in 4..5) {
                val pkg = parts[0]
                val platform = parts[1]
                val owner = parts[2]
                val appName = parts[3]
                try {
                    val info = pm.getPackageInfo(pkg, 0)
                    val label = info.applicationInfo?.loadLabel(pm)?.toString() ?: pkg
                    val version = info.versionName ?: ""
                    val icon = info.applicationInfo?.loadIcon(pm)
                    appList.add(InstalledApp(pkg, label, version, icon, platform, owner, appName))
                } catch (e: Exception) {
                }
            }
        }
        withContext(Dispatchers.Main) {
            installedApps = appList.sortedBy { it.label }
            hasLoadedApps = true
        }
    }

    LaunchedEffect(refreshTrigger) {
        coroutineScope {
            launch { refreshFiles() }
            launch { refreshInstalledApps() }
        }
    }

    if (selectedFileForDialog != null) {
        val file = selectedFileForDialog!!
        val fileName = file.name
        val parts = fileName.removeSuffix(".apk").split("_")
        val platform = parts.getOrNull(0) ?: ""
        val owner = parts.getOrNull(1) ?: ""
        val appName = parts.getOrNull(2) ?: ""
        val version = parts.getOrNull(3) ?: ""

        val downloadState = activeDownloads[fileName] ?: DownloadInfo()
        val isDownloadingGlobal = downloadState.isDownloading

        LaunchedEffect(file, isDownloadingGlobal) {
            if (!isDownloadingGlobal && file.exists()) {
                currentFileValid = isApkValid(context, file)
            }
        }
        val avatarModel = rememberPersistentAvatarModel(context, fileName)
        val initialDialogIcon = remember(file.name, file.lastModified()) { getFastCachedApkIcon(context, file) }
        val apkIcon by produceState<Drawable?>(initialValue = initialDialogIcon, key1 = file, key2 = isDownloadingGlobal, key3 = isRepairingLocal) {
            if (!isDownloadingGlobal && !isRepairingLocal && file.exists()) {
                value = withContext(Dispatchers.IO) { getApkIcon(context, file) }
            }
        }
        val dialogIconPainter = rememberDrawablePainter(apkIcon)

        AlertDialog(onDismissRequest = { if (!isRepairingLocal) selectedFileForDialog = null }, confirmButton = {}, title = null, text = {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (dialogIconPainter != null) {
                    androidx.compose.foundation.Image(painter = dialogIconPainter, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)))
                } else if (avatarModel != null) {
                    AsyncImage(model = avatarModel, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)))
                } else {
                    Icon(Icons.Default.Android, null, modifier = Modifier.size(80.dp), tint = Color.Gray)
                }
                Spacer(modifier = Modifier.height(16.dp)); Text(appName.ifBlank { file.name }, fontWeight = FontWeight.Bold, fontSize = 20.sp, textAlign = TextAlign.Center)
                if (version.isNotBlank()) Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp), modifier = Modifier.padding(top = 4.dp).clickable { showUpdatePanel = file; selectedFileForDialog = null }) { Text("${t("version", languageSetting)} $version", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold) }

                if (!currentFileValid && !isDownloadingGlobal && file.exists()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                        Icon(Icons.Default.Warning, null, tint = Color.Red, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(t("apk_corrupted", languageSetting), color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text("${file.length() / (1024 * 1024)} MB", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp)); Spacer(modifier = Modifier.height(24.dp))

                if (isRepairingLocal || isDownloadingGlobal) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)))
                    Text(if (isDownloadingGlobal) downloadState.progress else repairProgressLocal, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                } else {
                    Button(onClick = { installApk(context, file); selectedFileForDialog = null }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = if(currentFileValid) MaterialTheme.colorScheme.primary else Color.Gray)) { Icon(Icons.Default.Download, null); Spacer(modifier = Modifier.width(10.dp)); Text(t("install", languageSetting), fontWeight = FontWeight.Bold) }

                    if (!currentFileValid && platform.isNotBlank() && owner.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = {
                            isRepairingLocal = true
                            activeDownloads[fileName] = DownloadInfo(isDownloading = true, progress = t("repairing", languageSetting))
                            globalScope.launch {
                                val success = repairApk(context, file, platform, owner, appName, version, githubToken, codebergToken, languageSetting) {
                                    repairProgressLocal = it
                                    activeDownloads[fileName] = DownloadInfo(isDownloading = true, progress = it)
                                }
                                isRepairingLocal = false
                                activeDownloads[fileName] = DownloadInfo(isDownloading = false, isDownloaded = success)
                                currentFileValid = isApkValid(context, file)
                                if (success) { globalScope.launch { refreshFiles() } }
                            }
                        }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA000))) {
                            Icon(Icons.Default.Build, null); Spacer(modifier = Modifier.width(10.dp)); Text(t("repair", languageSetting), fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp)); TextButton(onClick = { file.delete(); activeDownloads.remove(file.name); globalScope.launch { refreshFiles() }; selectedFileForDialog = null }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFEF5350))) { Icon(Icons.Default.Delete, null, modifier = Modifier.size(20.dp)); Spacer(modifier = Modifier.width(8.dp)); Text(t("delete_apk", languageSetting), fontWeight = FontWeight.Medium) }
                }
            }
        })
    }

    if (selectedAppForDialog != null) {
        val app = selectedAppForDialog!!
        AlertDialog(onDismissRequest = { selectedAppForDialog = null }, confirmButton = {}, title = null, text = {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = {
                        val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                        val metaMapping = prefs.getStringSet("INSTALLED_APPS_META", emptySet())?.toMutableSet() ?: mutableSetOf()
                        metaMapping.removeAll { it.startsWith("${app.packageName}|") }
                        prefs.edit().putStringSet("INSTALLED_APPS_META", metaMapping).apply()
                        selectedAppForDialog = null
                        globalScope.launch { refreshInstalledApps() }
                    },
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 12.dp, y = (-12).dp)
                ) {
                    Icon(Icons.Default.Close, null, tint = Color(0xFFEF5350), modifier = Modifier.size(20.dp))
                }

                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val appIconPainter = rememberDrawablePainter(app.icon)
                    if (appIconPainter != null) {
                        androidx.compose.foundation.Image(painter = appIconPainter, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)))
                    } else {
                        Icon(Icons.Default.Android, null, modifier = Modifier.size(80.dp), tint = Color.Gray)
                    }
                    Spacer(modifier = Modifier.height(16.dp)); Text(app.label, fontWeight = FontWeight.Bold, fontSize = 20.sp, textAlign = TextAlign.Center)
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp), modifier = Modifier.padding(top = 4.dp).clickable { showAppUpdatePanel = app; selectedAppForDialog = null }) {
                        Text("${t("version", languageSetting)} ${app.version}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(onClick = {
                        val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                        if (intent != null) context.startActivity(intent)
                        selectedAppForDialog = null
                    }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Default.Launch, null); Spacer(modifier = Modifier.width(10.dp)); Text(t("open_app", languageSetting), fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp));
                    TextButton(onClick = {
                        val intent = Intent(Intent.ACTION_DELETE).apply {
                            data = android.net.Uri.parse("package:${app.packageName}")
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(intent)
                        selectedAppForDialog = null
                    }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFEF5350))) {
                        Icon(Icons.Default.Delete, null, modifier = Modifier.size(20.dp)); Spacer(modifier = Modifier.width(8.dp)); Text(t("uninstall", languageSetting), fontWeight = FontWeight.Medium)
                    }
                }
            }
        })
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth().height(42.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Text(t("apk_manager_title", languageSetting), fontSize = 22.sp, fontWeight = FontWeight.Bold, softWrap = false, modifier = Modifier.weight(1f).padding(end = 6.dp))

                Row(
                    modifier = Modifier
                        .width(160.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Surface(
                        onClick = { selectedSubTab = 0 },
                        color = if (selectedSubTab == 0) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(21.dp),
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(t("tab_apks", languageSetting), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (selectedSubTab == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    Surface(
                        onClick = { selectedSubTab = 1 },
                        color = if (selectedSubTab == 1) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(21.dp),
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(t("tab_apps", languageSetting), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (selectedSubTab == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

        Spacer(modifier = Modifier.height(16.dp))

        androidx.compose.animation.Crossfade(targetState = selectedSubTab, animationSpec = tween(durationMillis = 250), modifier = Modifier.fillMaxSize()) { tab ->
                if (tab == 0) {
                    val displayList = remember(downloadedFiles, activeDownloads.size) {
                        val list = downloadedFiles.toMutableList()
                        activeDownloads.keys.forEach { name ->
                            if (list.none { it.name == name }) {
                                val file = java.io.File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS), name)
                                if (file.exists() || activeDownloads[name]?.isDownloading == true) {
                                    list.add(file)
                                }
                            }
                        }
                        list.sortedByDescending { it.lastModified() }
                    }
                    val groupedList = remember(displayList) {
                        displayList.groupBy { file ->
                            val parts = file.name.removeSuffix(".apk").split("_")
                            val platform = parts.getOrNull(0) ?: ""
                            val owner = parts.getOrNull(1) ?: ""
                            val appName = parts.getOrNull(2) ?: ""
                            if (platform.isNotBlank() && owner.isNotBlank() && appName.isNotBlank()) {
                                "${platform}_${owner}_${appName}"
                            } else {
                                file.name
                            }
                        }.map { (key, files) ->
                            val sortedFiles = files.sortedByDescending { it.lastModified() }
                            val newestFile = sortedFiles.first()
                            val parts = newestFile.name.removeSuffix(".apk").split("_")
                            RepoApkGroup(
                                repoKey = key,
                                platform = parts.getOrNull(0) ?: "",
                                owner = parts.getOrNull(1) ?: "",
                                appName = parts.getOrNull(2) ?: newestFile.name,
                                files = sortedFiles
                            )
                        }
                    }

                    if (groupedList.isEmpty()) {
                        if (hasLoadedFiles) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(t("no_apks_downloaded", languageSetting))
                            }
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                            items(groupedList, key = { it.repoKey }) { group ->
                                val newestFile = group.files.first()
                                val isExpanded = expandedRepoKeys[group.repoKey] == true
                                val versionCount = group.files.size

                                if (versionCount == 1) {
                                    val fileName = newestFile.name
                                    val parts = fileName.removeSuffix(".apk").split("_")
                                    val isDownloading = activeDownloads[fileName]?.isDownloading == true
                                    val avatarModel = rememberPersistentAvatarModel(context, newestFile.name)
                                    val isValid by produceState(initialValue = true, key1 = newestFile, key2 = isDownloading) {
                                        if (!isDownloading) value = withContext(Dispatchers.IO) { isApkValid(context, newestFile) }
                                    }
                                    val initialIcon = remember(newestFile.name, newestFile.lastModified()) { getFastCachedApkIcon(context, newestFile) }
                                    val apkIcon by produceState<Drawable?>(initialValue = initialIcon, key1 = newestFile, key2 = isDownloading) {
                                        if (isValid && !isDownloading && newestFile.exists()) {
                                            val full = withContext(Dispatchers.IO) { getFullApkIcon(context, newestFile) }
                                            if (full != null && full != value) value = full
                                        }
                                    }
                                    val fileLengthMb = remember(newestFile.name, newestFile.lastModified()) { newestFile.length() / (1024 * 1024) }

                                    Card(
                                        modifier = Modifier.fillMaxWidth().clickable { selectedFileForDialog = newestFile },
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))) {
                                                val cardIconPainter = rememberDrawablePainter(apkIcon)
                                                if (cardIconPainter != null) {
                                                    androidx.compose.foundation.Image(
                                                        painter = cardIconPainter,
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else if (avatarModel != null) {
                                                    AsyncImage(
                                                        model = avatarModel,
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Icon(Icons.Default.Android, null, modifier = Modifier.fillMaxSize(), tint = Color.Gray)
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(parts.getOrNull(2) ?: newestFile.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    if (!isValid) { Spacer(Modifier.width(8.dp)); Icon(Icons.Default.Warning, null, tint = Color.Red, modifier = Modifier.size(16.dp)) }
                                                    if (isDownloading) { Spacer(Modifier.width(8.dp)); CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) }
                                                }
                                                Text(if (isDownloading) activeDownloads[fileName]?.progress ?: "" else "$fileLengthMb MB", fontSize = 12.sp, color = Color.Gray)
                                            }
                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.Gray)
                                        }
                                    }
                                } else {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMedium)),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            val fileName = newestFile.name
                                            val parts = fileName.removeSuffix(".apk").split("_")
                                            val isDownloading = activeDownloads[fileName]?.isDownloading == true
                                            val avatarModel = rememberPersistentAvatarModel(context, newestFile.name)
                                            val isValid by produceState(initialValue = true, key1 = newestFile, key2 = isDownloading) {
                                                if (!isDownloading) value = withContext(Dispatchers.IO) { isApkValid(context, newestFile) }
                                            }
                                            val initialIcon = remember(newestFile.name, newestFile.lastModified()) { getFastCachedApkIcon(context, newestFile) }
                                            val apkIcon by produceState<Drawable?>(initialValue = initialIcon, key1 = newestFile, key2 = isDownloading) {
                                                if (isValid && !isDownloading && newestFile.exists()) {
                                                    val full = withContext(Dispatchers.IO) { getFullApkIcon(context, newestFile) }
                                                    if (full != null && full != value) value = full
                                                }
                                            }
                                            val groupIcon = apkIcon ?: remember(group.files, apkIcon) {
                                                group.files.firstNotNullOfOrNull { getFastCachedApkIcon(context, it) }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { expandedRepoKeys[group.repoKey] = !isExpanded }
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))) {
                                                    val groupIconPainter = rememberDrawablePainter(groupIcon)
                                                    if (groupIconPainter != null) {
                                                        androidx.compose.foundation.Image(
                                                            painter = groupIconPainter,
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else if (avatarModel != null) {
                                                        AsyncImage(
                                                            model = avatarModel,
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Icon(Icons.Default.Android, null, modifier = Modifier.fillMaxSize(), tint = Color.Gray)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(parts.getOrNull(2) ?: newestFile.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        if (!isValid) { Spacer(Modifier.width(8.dp)); Icon(Icons.Default.Warning, null, tint = Color.Red, modifier = Modifier.size(16.dp)) }
                                                        if (isDownloading) { Spacer(Modifier.width(8.dp)); CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) }
                                                    }
                                                    val totalGroupMb = remember(group.files) { group.files.sumOf { it.length() } / (1024 * 1024) }
                                                    Text(
                                                        if (isExpanded) {
                                                            "$versionCount ${t("versions_available", languageSetting)}"
                                                        } else if (isDownloading) {
                                                            activeDownloads[fileName]?.progress ?: ""
                                                        } else {
                                                            "$totalGroupMb MB"
                                                        },
                                                        fontSize = 12.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                                Surface(
                                                    color = if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            if (isExpanded) {
                                                                t("close", languageSetting)
                                                            } else {
                                                                "$versionCount ${t("versions_count", languageSetting)}"
                                                            },
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Icon(
                                                            imageVector = if (isExpanded) Icons.Default.Close else Icons.Default.KeyboardArrowDown,
                                                            contentDescription = if (isExpanded) "Zuklappen" else "Aufklappen",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            AnimatedVisibility(
                                                visible = isExpanded,
                                                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMedium)) + fadeIn(animationSpec = tween(durationMillis = 150)),
                                                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMedium)) + fadeOut(animationSpec = tween(durationMillis = 150))
                                            ) {
                                                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                                                    group.files.forEachIndexed { index, file ->
                                                        val itemFileName = file.name
                                                        val itemParts = itemFileName.removeSuffix(".apk").split("_")
                                                        val isItemDownloading = activeDownloads[itemFileName]?.isDownloading == true
                                                        val itemAvatarModel = rememberPersistentAvatarModel(context, file.name)
                                                        val isItemValid by produceState(initialValue = true, key1 = file, key2 = isItemDownloading) {
                                                            if (!isItemDownloading) value = withContext(Dispatchers.IO) { isApkValid(context, file) }
                                                        }
                                                        val itemInitialIcon = remember(file.name, file.lastModified()) { getFastCachedApkIcon(context, file) }
                                                        val itemApkIcon by produceState<Drawable?>(initialValue = itemInitialIcon, key1 = file, key2 = isItemDownloading) {
                                                            if (isItemValid && !isItemDownloading && file.exists()) {
                                                                val full = withContext(Dispatchers.IO) { getFullApkIcon(context, file) }
                                                                if (full != null && full != value) value = full
                                                            }
                                                        }
                                                        val rawVer = itemParts.getOrNull(3) ?: ""
                                                        val displayVer = if (rawVer.isNotBlank()) "v${rawVer.removePrefix("v")}" else file.name

                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable { selectedFileForDialog = file }
                                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp))) {
                                                                val subItemIconPainter = rememberDrawablePainter(itemApkIcon)
                                                                if (subItemIconPainter != null) {
                                                                    androidx.compose.foundation.Image(
                                                                        painter = subItemIconPainter,
                                                                        contentDescription = null,
                                                                        contentScale = ContentScale.Crop,
                                                                        modifier = Modifier.fillMaxSize()
                                                                    )
                                                                } else if (itemAvatarModel != null) {
                                                                    AsyncImage(
                                                                        model = itemAvatarModel,
                                                                        contentDescription = null,
                                                                        contentScale = ContentScale.Crop,
                                                                        modifier = Modifier.fillMaxSize()
                                                                    )
                                                                } else {
                                                                    Icon(Icons.Default.Android, null, modifier = Modifier.fillMaxSize(), tint = Color.Gray)
                                                                }
                                                            }
                                                            Spacer(modifier = Modifier.width(10.dp))
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                    Text(
                                                                        displayVer,
                                                                        fontWeight = FontWeight.Bold,
                                                                        fontSize = 13.sp,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis
                                                                    )
                                                                    if (!isItemValid) { Spacer(Modifier.width(6.dp)); Icon(Icons.Default.Warning, null, tint = Color.Red, modifier = Modifier.size(14.dp)) }
                                                                    if (isItemDownloading) { Spacer(Modifier.width(6.dp)); CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) }
                                                                }
                                                                Text(if (isItemDownloading) activeDownloads[itemFileName]?.progress ?: "" else "${file.length() / (1024 * 1024)} MB", fontSize = 11.sp, color = Color.Gray)
                                                            }
                                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                                        }

                                                        if (index < group.files.size - 1) {
                                                            HorizontalDivider(modifier = Modifier.padding(start = 62.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (installedApps.isEmpty()) {
                        if (hasLoadedApps) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(t("no_apps", languageSetting)) }
                        }
                    } else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) { items(installedApps, key = { it.packageName }) { app ->
                        Card(modifier = Modifier.fillMaxWidth().clickable { selectedAppForDialog = app }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                val isChecking = app.packageName !in appUpdatesMap
                                Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                    Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))) {
                                        if (app.icon != null) {
                                            androidx.compose.foundation.Image(painter = rememberAsyncImagePainter(app.icon), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                        } else {
                                            Icon(Icons.Default.Android, null, modifier = Modifier.fillMaxSize(), tint = Color.Gray)
                                        }
                                    }
                                    if (isChecking) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.requiredSize(54.dp),
                                            color = Color.White,
                                            strokeWidth = 2.5.dp,
                                            strokeCap = StrokeCap.Round,
                                            trackColor = Color.Transparent
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp));
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.label, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${t("version", languageSetting)} ${app.version}", fontSize = 12.sp, color = Color.Gray)
                                }

                                val hasUpdate = appUpdatesMap[app.packageName] ?: false
                                LaunchedEffect(app.packageName) {
                                    if (app.packageName !in appUpdatesMap) {
                                        withContext(Dispatchers.IO) {
                                            val rels = if (app.platform == "GitHub") fetchGitHubReleases(app.owner, app.appName, githubToken)
                                                       else if (app.platform == "Codeberg") fetchCodebergReleases(app.owner, app.appName, codebergToken)
                                                       else emptyList()

                                            val latest = selectReleaseByChannel(rels, releaseChannel)

                                            val isNewer = latest != null && isNewerVersion(app.version, latest.version)
                                            withContext(Dispatchers.Main) {
                                                appUpdatesMap[app.packageName] = isNewer
                                            }
                                        }
                                    }
                                }

                                if (hasUpdate) {
                                    Surface(
                                        onClick = { showAppUpdatePanel = app },
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                        shape = CircleShape,
                                        modifier = Modifier.padding(end = 12.dp)
                                    ) {
                                        Text(t("update_notice", languageSetting), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }

                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.Gray)
                            }
                        }
                    } }
                }
            }
        }

    if (selectedSubTab == 1) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            FloatingActionButton(
                onClick = { showImportDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Icon(Icons.Default.Add, null)
            }
        }
    }
}

    if (showImportDialog) {
        DeviceAppPicker(
            githubToken = githubToken,
            codebergToken = codebergToken,
            languageSetting = languageSetting,
            onDismiss = { showImportDialog = false },
            onImportComplete = {
                showImportDialog = false
                globalScope.launch { refreshInstalledApps() }
            }
        )
    }

    if (showUpdatePanel != null) {
        val file = showUpdatePanel!!
        val fileName = file.name
        val parts = fileName.removeSuffix(".apk").split("_")
        val platform = parts.getOrNull(0) ?: ""
        val owner = parts.getOrNull(1) ?: ""
        val appName = parts.getOrNull(2) ?: ""
        val version = parts.getOrNull(3) ?: ""

        AppUpdatePanelDialog(platform, owner, appName, version, githubToken, codebergToken, languageSetting, context, fileName, file, activeDownloads, globalScope, onRefresh = { globalScope.launch { refreshFiles(); refreshInstalledApps() } }, onDismiss = { showUpdatePanel = null }, onOpenApkDetail = { selectedFileForDialog = it }, onDownloadStarted = { selectedSubTab = 0 }, releaseChannel = releaseChannel)
    }

    if (showAppUpdatePanel != null) {
        val app = showAppUpdatePanel!!
        val appVersion = try { context.packageManager.getPackageInfo(app.packageName, 0).versionName ?: app.version } catch (e: Exception) { app.version }
        val fileName = "${app.platform}_${app.owner}_${app.appName}_${appVersion}.apk"
        AppUpdatePanelDialog(app.platform, app.owner, app.appName, appVersion, githubToken, codebergToken, languageSetting, context, fileName, null, activeDownloads, globalScope, onRefresh = { globalScope.launch { refreshFiles(); refreshInstalledApps() } }, onDismiss = { showAppUpdatePanel = null }, onOpenApkDetail = { selectedFileForDialog = it; selectedSubTab = 0 }, onDownloadStarted = { selectedSubTab = 0 }, releaseChannel = releaseChannel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUpdatePanelDialog(
    platform: String, owner: String, appName: String, version: String,
    githubToken: String, codebergToken: String, languageSetting: String,
    context: android.content.Context, fileName: String, fileToDelete: java.io.File?,
    activeDownloads: MutableMap<String, DownloadInfo>, globalScope: CoroutineScope,
    onRefresh: () -> Unit, onDismiss: () -> Unit,
    onOpenApkDetail: (java.io.File) -> Unit = {},
    onDownloadStarted: () -> Unit = {},
    releaseChannel: String = "Newest"
) {
    var latestRelease by remember { mutableStateOf<AppRelease?>(null) }
    var isSearching by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val rels = if (platform == "GitHub") fetchGitHubReleases(owner, appName, githubToken)
        else if (platform == "Codeberg") fetchCodebergReleases(owner, appName, codebergToken)
        else emptyList()

        latestRelease = selectReleaseByChannel(rels, releaseChannel)
        isSearching = false
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(t("updates", languageSetting), fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) } }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (isSearching) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            Spacer(Modifier.height(16.dp))
                            Text(t("searching_updates", languageSetting), color = Color.Gray)
                        }
                    }
                } else if (latestRelease != null) {
                    val lr = latestRelease!!
                    val isNewer = isNewerVersion(version, lr.version)

                    Column(modifier = Modifier.padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(if(isNewer) Icons.Default.NewReleases else Icons.Default.CheckCircle, null, modifier = Modifier.size(72.dp), tint = if(isNewer) MaterialTheme.colorScheme.primary else Color(0xFF4CAF50))
                        Spacer(Modifier.height(16.dp))
                        Text(if (isNewer) t("update_available_msg", languageSetting) else t("no_update_found", languageSetting), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    }

                    Spacer(Modifier.height(32.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(16.dp)) {
                            Text(t("current_version", languageSetting), fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(version, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                        Column(modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(if(isNewer) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant).padding(16.dp)) {
                            Text(t("new_version", languageSetting), fontSize = 11.sp, color = if(isNewer) MaterialTheme.colorScheme.primary else Color.Gray, fontWeight = FontWeight.Bold)
                            Text(lr.version, fontSize = 18.sp, fontWeight = FontWeight.Black, color = if(isNewer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    if (lr.body.isNotBlank()) {
                        Spacer(Modifier.height(32.dp))
                        Text(t("changelog", languageSetting), fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                        Spacer(Modifier.height(8.dp))
                        Box(modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(16.dp).verticalScroll(rememberScrollState())) {
                            MarkdownBody(lr.body, languageSetting = languageSetting)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (isNewer) {
                        val newFileName = "${platform}_${owner}_${appName}_${lr.version}.apk"
                        val targetFile = java.io.File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS), newFileName)
                        val isDownloaded = targetFile.exists() && isApkValid(context, targetFile)

                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = {
                                if (isDownloaded) {
                                    onDismiss()
                                    onOpenApkDetail(targetFile)
                                } else {
                                    onDismiss()
                                    activeDownloads[newFileName] = DownloadInfo(isDownloading = true)
                                    onDownloadStarted()
                                    globalScope.launch {
                                        val newFile = downloadApk(context, newFileName, lr.downloadUrl, if(platform=="GitHub") githubToken else codebergToken, languageSetting) {
                                            activeDownloads[newFileName] = DownloadInfo(progress = it, isDownloading = true)
                                        }
                                        if (newFile != null) {
                                            withContext(Dispatchers.Main) {
                                                activeDownloads[newFileName] = DownloadInfo(isDownloaded = true, isDownloading = false)
                                                onRefresh()
                                            }
                                        } else {
                                            activeDownloads.remove(newFileName)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(64.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (isDownloaded) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                        ) {
                            Icon(if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download, null)
                            Spacer(Modifier.width(12.dp))
                            Text(if (isDownloaded) t("install", languageSetting) else t("update_button", languageSetting), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                } else {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(t("no_update_found", languageSetting), color = Color.Gray)
                    }
                }
            }
        }
    }
}




@Composable
fun UserProfileHeaderCard(
    owner: String,
    userProfile: UserProfile?,
    currentAvatarUrl: String,
    languageSetting: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val avatar = userProfile?.avatarUrl?.ifEmpty { currentAvatarUrl } ?: currentAvatarUrl
                if (avatar.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(2.dp)
                    ) {
                        AsyncImage(
                            model = avatar,
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    val displayName = userProfile?.name?.ifBlank { owner } ?: owner
                    Text(
                        text = displayName,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "@$owner",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${userProfile?.followers ?: 0} ${t("followers", languageSetting)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (userProfile != null && userProfile.bio.isNotBlank()) {
                HorizontalDivider(
                    modifier = Modifier.padding(top = 14.dp, bottom = 12.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                Text(
                    text = userProfile.bio,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullRepoListScreen(owner: String, title: String, token: String, platform: String, appsOnly: Boolean = false, isOwnProfile: Boolean = false, ownerAvatarUrl: String = "", onBack: () -> Unit, onAppSelected: (OpenSourceApp) -> Unit = {}, onRepoSelected: (SimpleRepo) -> Unit = {}, onRepoSelectedPR: (SimpleRepo) -> Unit = {}, onRepoSelectedReleases: (SimpleRepo) -> Unit = {}, githubToken: String = "", codebergToken: String = "", languageSetting: String) {
    val scope = rememberCoroutineScope()
    BackHandler { onBack() }
    var repos by remember { mutableStateOf<List<SimpleRepo>>(emptyList()) }; var isLoading by remember { mutableStateOf(true) }
    var currentAvatarUrl by remember { mutableStateOf(ownerAvatarUrl) }; var statusText by remember { mutableStateOf("") }
    var userProfile by remember { mutableStateOf<UserProfile?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }; var repoToDelete by remember { mutableStateOf<SimpleRepo?>(null) }
    var repoToRename by remember { mutableStateOf<SimpleRepo?>(null) }; var renameRepoNameInput by remember { mutableStateOf("") }
    var newRepoName by remember { mutableStateOf("") }; var newRepoDesc by remember { mutableStateOf("") }; var isPrivate by remember { mutableStateOf(false) }
    fun refresh() { scope.launch {
        isLoading = true; statusText = if (appsOnly) t("loading_profile", languageSetting) else ""
        val profile = if (platform == "GitHub") fetchGitHubProfile(token, owner) else fetchCodebergProfile(token, owner)
        if (profile != null) {
            userProfile = profile
            if (currentAvatarUrl.isEmpty()) currentAvatarUrl = profile.avatarUrl
        }
        val all = if (platform == "GitHub") fetchGitHubReposForOwner(owner, token, isOwnProfile) else fetchCodebergReposForOwner(owner, token, isOwnProfile)
        if (appsOnly) { repos = all.map { repo -> async { if (fetchReleasesForApp(OpenSourceApp(id = "${repo.owner}/${repo.name}", name = repo.name, owner = repo.owner, platform = platform, description = repo.description, repoUrl = repo.htmlUrl, avatarUrl = currentAvatarUrl), githubToken, codebergToken).isNotEmpty()) repo else null } }.awaitAll().filterNotNull(); if (repos.isEmpty()) statusText = t("no_apps", languageSetting) } else repos = all
        isLoading = false
    } }
    LaunchedEffect(Unit) { refresh() }
    var showActionChoice by remember { mutableStateOf<SimpleRepo?>(null) }
    var currentlySwipedRepoByUrl by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(title) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, t("cancel", languageSetting)) } }) },
        floatingActionButton = { if (isOwnProfile) FloatingActionButton(onClick = { showCreateDialog = true }) { Icon(Icons.Default.Add, null) } }
    ) { padding ->
        if (isLoading) Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant); if (statusText.isNotEmpty()) { Spacer(Modifier.height(16.dp)); Text(statusText, color = Color.Gray) } } }
        else LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            if (!isOwnProfile) {
                item(key = "user_profile_header") {
                    UserProfileHeaderCard(
                        owner = owner,
                        userProfile = userProfile,
                        currentAvatarUrl = currentAvatarUrl,
                        languageSetting = languageSetting
                    )
                }
                item(key = "apps_section_title") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 8.dp, start = 4.dp, end = 4.dp)
                    ) {
                        Text(
                            text = if (languageSetting == "de") "Apps" else "Apps",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (repos.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${repos.size}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
            if (repos.isEmpty() && statusText.isNotEmpty()) {
                item(key = "empty_status_message") {
                    Box(Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                        Text(statusText, color = Color.Gray)
                    }
                }
            } else {
                items(repos, key = { it.htmlUrl }) { repo ->
                    if (isOwnProfile) {
                        val state = rememberSwipeToDismissBoxState(confirmValueChange = {
                            if (it == SwipeToDismissBoxValue.EndToStart) {
                                if (repoToRename == null) { repoToDelete = repo; false } else false
                            } else if (it == SwipeToDismissBoxValue.StartToEnd) {
                                if (repoToDelete == null) { repoToRename = repo; renameRepoNameInput = repo.name; false } else false
                            } else false
                        })
                        LaunchedEffect(state.currentValue) {
                            if (state.currentValue != SwipeToDismissBoxValue.Settled) {
                                currentlySwipedRepoByUrl = repo.htmlUrl
                            } else if (currentlySwipedRepoByUrl == repo.htmlUrl) {
                                currentlySwipedRepoByUrl = null
                            }
                        }
                        val isAnyOtherSwiped = currentlySwipedRepoByUrl != null && currentlySwipedRepoByUrl != repo.htmlUrl
                        SwipeToDismissBox(
                            state = state,
                            enableDismissFromStartToEnd = !isAnyOtherSwiped,
                            enableDismissFromEndToStart = !isAnyOtherSwiped,
                            modifier = Modifier.pointerInput(repo.htmlUrl) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        if (event.type == PointerEventType.Press) {
                                            if (currentlySwipedRepoByUrl == null) {
                                                currentlySwipedRepoByUrl = repo.htmlUrl
                                            }
                                        } else if (event.type == PointerEventType.Release) {
                                            if (state.currentValue == SwipeToDismissBoxValue.Settled && currentlySwipedRepoByUrl == repo.htmlUrl) {
                                                currentlySwipedRepoByUrl = null
                                            }
                                        }
                                    }
                                }
                            },
                            backgroundContent = {
                                val direction = state.dismissDirection
                                val color = when (direction) {
                                    SwipeToDismissBoxValue.EndToStart -> Color(0xFFEF5350)
                                    SwipeToDismissBoxValue.StartToEnd -> Color(0xFF4CAF50)
                                    else -> Color.Transparent
                                }
                                Box(modifier = Modifier.fillMaxSize().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(color)) {
                                    if (direction == SwipeToDismissBoxValue.EndToStart) {
                                        Row(modifier = Modifier.align(Alignment.CenterEnd).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(t("delete", languageSetting), color = Color.White, fontWeight = FontWeight.Bold); Spacer(Modifier.width(12.dp)); Icon(Icons.Default.Delete, null, tint = Color.White)
                                        }
                                    } else if (direction == SwipeToDismissBoxValue.StartToEnd) {
                                        Row(modifier = Modifier.align(Alignment.CenterStart).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Edit, null, tint = Color.White); Spacer(Modifier.width(12.dp)); Text(t("rename", languageSetting), color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        ) {
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { showActionChoice = repo }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(repo.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                                        Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp)); Spacer(modifier = Modifier.width(4.dp)); Text("${repo.stars}", fontSize = 14.sp) }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${t("by", languageSetting)} ${repo.owner}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = if (repo.isPrivate) t("repo_private", languageSetting) else t("repo_public", languageSetting),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (repo.isPrivate) Color(0xFFEF5350) else Color(0xFF4CAF50),
                                            modifier = Modifier
                                                .background(
                                                    color = (if (repo.isPrivate) Color(0xFFEF5350) else Color(0xFF4CAF50)).copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    else RepoCard(repo, languageSetting = languageSetting) { onAppSelected(OpenSourceApp(id = "${repo.owner}/${repo.name}", name = repo.name, owner = repo.owner, platform = platform, description = repo.description, repoUrl = repo.htmlUrl, avatarUrl = currentAvatarUrl)) }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        if (showCreateDialog) AlertDialog(onDismissRequest = { showCreateDialog = false }, title = { Text(t("new_github_project", languageSetting).replace("GitHub", platform)) }, text = { Column { OutlinedTextField(value = newRepoName, onValueChange = { newRepoName = it }, label = { Text(t("project_name", languageSetting)) }); Spacer(modifier = Modifier.height(8.dp)); OutlinedTextField(value = newRepoDesc, onValueChange = { newRepoDesc = it }, label = { Text(t("description", languageSetting)) }); Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = isPrivate, onCheckedChange = { isPrivate = it }); Text(t("private_repository", languageSetting)) } } }, confirmButton = { Button(onClick = { scope.launch { val success = if (platform == "GitHub") createGitHubRepo(token, newRepoName, newRepoDesc, isPrivate) else createCodebergRepo(token, newRepoName, newRepoDesc, isPrivate); if (success) { showCreateDialog = false; refresh() } } }) { Text(t("create", languageSetting)) } }, dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text(t("cancel", languageSetting)) } })
        if (repoToDelete != null) AlertDialog(onDismissRequest = { repoToDelete = null }, title = { Text(t("delete_project_title", languageSetting)) }, text = { Text(t("delete_project_confirm", languageSetting).replace("%s", repoToDelete!!.name)) }, confirmButton = { Button(onClick = { val r = repoToDelete!!; repoToDelete = null; scope.launch { if (if (platform == "GitHub") deleteGitHubRepo(token, owner, r.name) else deleteCodebergRepo(token, owner, r.name)) refresh() } }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text(t("yes_delete", languageSetting)) } }, dismissButton = { TextButton(onClick = { repoToDelete = null }) { Text(t("cancel", languageSetting)) } })
        if (repoToRename != null) AlertDialog(onDismissRequest = { repoToRename = null }, title = { Text(t("rename_project_title", languageSetting)) }, text = { Column { OutlinedTextField(value = renameRepoNameInput, onValueChange = { renameRepoNameInput = it }, label = { Text(t("new_name", languageSetting)) }) } }, confirmButton = { Button(onClick = { val r = repoToRename!!; repoToRename = null; scope.launch { if (if (platform == "GitHub") renameGitHubRepo(token, owner, r.name, renameRepoNameInput) else renameCodebergRepo(token, owner, r.name, renameRepoNameInput)) refresh() } }) { Text(t("rename", languageSetting)) } }, dismissButton = { TextButton(onClick = { repoToRename = null }) { Text(t("cancel", languageSetting)) } })

        if (showActionChoice != null) {
            AlertDialog(
                onDismissRequest = { showActionChoice = null },
                confirmButton = {},
                title = null,
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = t("select_action", languageSetting),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = showActionChoice!!.name,
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                        )

                        Button(
                            onClick = { onRepoSelected(showActionChoice!!); showActionChoice = null },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Edit, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(t("editor", languageSetting), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {
                                onRepoSelectedPR(showActionChoice!!)
                                showActionChoice = null
                            },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Merge, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(t("pull_requests", languageSetting), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = { onRepoSelectedReleases(showActionChoice!!); showActionChoice = null },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(t("releases", languageSetting), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        TextButton(onClick = { showActionChoice = null }) {
                            Text(t("cancel", languageSetting), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectFilesScreen(
    repo: SimpleRepo,
    token: String,
    platform: String,
    onBack: () -> Unit,
    onFileClick: (ProjectFile) -> Unit,
    languageSetting: String,
    selectedBranch: String?,
    onBranchChange: (String) -> Unit
) {
    val context = LocalContext.current; val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var currentPath by remember { mutableStateOf("") }
    var files by remember { mutableStateOf<List<ProjectFile>>(emptyList()) }; var isLoading by remember { mutableStateOf(true) }

    var selectedItemForMenu by remember { mutableStateOf<ProjectFile?>(null) }
    var menuTouchOffset by remember { mutableStateOf(DpOffset.Zero) }
    var itemToRename by remember { mutableStateOf<ProjectFile?>(null) }
    var itemToDelete by remember { mutableStateOf<ProjectFile?>(null) }
    var renameInputText by remember { mutableStateOf("") }
    var isOperating by remember { mutableStateOf(false) }

    var showCreateChoiceDialog by remember { mutableStateOf(false) }
    var showCreateFileDialog by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var newFileNameInput by remember { mutableStateOf("") }
    var newFolderNameInput by remember { mutableStateOf("") }

    var branches by remember { mutableStateOf<List<String>>(emptyList()) }
    var showBranchDropdown by remember { mutableStateOf(false) }

    fun refreshFiles() {
        isLoading = true
        scope.launch {
            files = fetchFilesFromPlatform(token, repo.owner, repo.name, platform, currentPath, selectedBranch)
            isLoading = false
        }
    }

    LaunchedEffect(repo) {
        scope.launch {
            val b = fetchBranches(token, repo.owner, repo.name, platform)
            branches = b
            if (selectedBranch == null && b.isNotEmpty()) {
                onBranchChange(repo.defaultBranch)
            }
        }
    }

    LaunchedEffect(currentPath, selectedBranch) { refreshFiles() }

    BackHandler {
        if (currentPath.isEmpty()) onBack()
        else {
            val parts = currentPath.split("/")
            currentPath = if (parts.size <= 1) "" else parts.dropLast(1).joinToString("/")
        }
    }

    var uploadQueue by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var currentUploadIndex by remember { mutableStateOf(0) }
    var currentUploadName by remember { mutableStateOf("") }
    var currentUploadSpeed by remember { mutableStateOf("0.0 MB/s") }
    var currentUploadProgress by remember { mutableStateOf(0f) }
    var uploadStatusMessage by remember { mutableStateOf("") }
    var isUploadingGlobal by remember { mutableStateOf(false) }
    var hasCheckedProPlan by remember { mutableStateOf(false) }
    var isGitHubProPlan by remember { mutableStateOf(false) }

    var completedFileNames by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(token) {
        if (platform == "GitHub" && token.isNotBlank() && !hasCheckedProPlan) {
            withContext(Dispatchers.IO) {
                try {
                    val req = Request.Builder()
                        .url("https://api.github.com/user")
                        .addHeader("Authorization", "Bearer $token")
                        .addHeader("User-Agent", "OpiStore")
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            val json = JSONObject(resp.body?.string() ?: "")
                            if (json.has("plan")) {
                                val planName = json.getJSONObject("plan").optString("name", "")
                                isGitHubProPlan = planName.lowercase() == "pro"
                            }
                        }
                    }
                } catch(e: Exception) {}
                hasCheckedProPlan = true
            }
        }
    }

    LaunchedEffect(uploadQueue.size) {
        if (uploadQueue.isNotEmpty() && !isUploadingGlobal) {
            isUploadingGlobal = true
            while (currentUploadIndex < uploadQueue.size) {
                val uri = uploadQueue[currentUploadIndex]
                val fileName = getFileName(context, uri)
                currentUploadName = fileName
                uploadStatusMessage = ""
                currentUploadSpeed = "0.0 MB/s"
                currentUploadProgress = 0f

                val occurrencesCount = uploadQueue.take(currentUploadIndex).count { getFileName(context, it) == fileName }
                val isAlreadyPresentOnServer = files.any { it.name == fileName }

                if (occurrencesCount > 0 || isAlreadyPresentOnServer || completedFileNames.contains(fileName)) {
                    currentUploadIndex++
                    continue
                }

                var fileSize = 0L
                try {
                    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (sizeIdx != -1) fileSize = cursor.getLong(sizeIdx)
                        }
                    }
                } catch(e: Exception) {}

                val maxLimit = if (platform == "GitHub" && !isGitHubProPlan) 100 * 1024 * 1024L else 2000 * 1024 * 1024L

                if (fileSize > maxLimit) {
                    currentUploadIndex++
                    continue
                }

                val bytes = try {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                } catch(e: Exception) { null }

                if (bytes == null) {
                    currentUploadIndex++
                    continue
                }

                val pathPrefix = if (currentPath.isEmpty()) "" else "$currentPath/"

                val totalPayloadSize = bytes.size
                var bytesSent = 0
                val base64Content = Base64.encodeToString(bytes, Base64.NO_WRAP)

                val startTime = System.currentTimeMillis()

                val progressJob = scope.launch {
                    while (bytesSent < totalPayloadSize && isUploadingGlobal) {
                        delay(200)
                        val elapsed = (System.currentTimeMillis() - startTime) / 1000f
                        val added = (5 * 1024 * 1024 * 0.2f).toInt()
                        bytesSent = (bytesSent + added).coerceAtMost(totalPayloadSize)
                        currentUploadProgress = bytesSent.toFloat() / totalPayloadSize

                        val currentSpeedBytes = if (elapsed > 0) bytesSent / elapsed else 0f
                        currentUploadSpeed = String.format("%.1f MB/s", currentSpeedBytes / (1024 * 1024))
                    }
                }

                val success = uploadFileToPlatform(token, repo.owner, repo.name, "$pathPrefix$fileName", base64Content, platform, languageSetting, selectedBranch)

                progressJob.cancel()
                bytesSent = totalPayloadSize
                currentUploadProgress = 1f

                if (success) {
                    completedFileNames = completedFileNames + fileName
                    delay(500)
                }
                currentUploadIndex++
            }
            if (completedFileNames.isNotEmpty()) {
                val count = completedFileNames.size
                val msg = if (languageSetting == "de") {
                    if (count > 1) "$count Dateien hochgeladen"
                    else "Datei hochgeladen"
                } else {
                    if (count > 1) "$count files got uploaded"
                    else "File got uploaded"
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
            uploadQueue = emptyList()
            currentUploadIndex = 0
            isUploadingGlobal = false
            completedFileNames = setOf()
            refreshFiles()
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris != null && uris.isNotEmpty()) {
            uploadQueue = uploadQueue + uris
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(repo.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (currentPath.isNotEmpty()) Text(currentPath, fontSize = 10.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentPath.isEmpty()) onBack()
                        else {
                            val parts = currentPath.split("/")
                            currentPath = if (parts.size <= 1) "" else parts.dropLast(1).joinToString("/")
                        }
                    }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, t("cancel", languageSetting)) }
                },
                actions = {
                    Box {
                        TextButton(onClick = { showBranchDropdown = true }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountTree, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(selectedBranch ?: "...", fontSize = 14.sp)
                                Icon(Icons.Default.ArrowDropDown, null)
                            }
                        }
                        DropdownMenu(expanded = showBranchDropdown, onDismissRequest = { showBranchDropdown = false }) {
                            branches.forEach { b ->
                                DropdownMenuItem(
                                    text = { Text(b) },
                                    onClick = {
                                        onBranchChange(b)
                                        showBranchDropdown = false
                                    },
                                    leadingIcon = { Icon(Icons.Default.AccountTree, null, modifier = Modifier.size(18.dp)) }
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                FloatingActionButton(
                    onClick = { showCreateChoiceDialog = true },
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(Icons.Default.Add, contentDescription = if (languageSetting == "de") "Datei erstellen" else "Create file")
                }
                Spacer(modifier = Modifier.height(12.dp))
                FloatingActionButton(
                    onClick = { picker.launch("*/*") }
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = if (languageSetting == "de") "Datei hochladen" else "Upload file")
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(Modifier.fillMaxSize()) {
                items(files) { f ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ListItem(
                            headlineContent = { Text(f.name) },
                            leadingContent = { Icon(if (f.type == "dir") Icons.Default.Folder else Icons.Default.Description, null, tint = if (f.type == "dir") Color.Cyan else Color.Gray) },
                            modifier = Modifier.combinedClickable(
                                onClick = {
                                    if (f.type == "dir") currentPath = f.path
                                    else onFileClick(f)
                                },
                                onLongClick = {
                                    selectedItemForMenu = f
                                }
                            )
                        )
                        Box(modifier = Modifier.align(Alignment.TopEnd)) {
                            DropdownMenu(
                                expanded = selectedItemForMenu == f,
                                onDismissRequest = { selectedItemForMenu = null },
                                offset = DpOffset((-16).dp, 0.dp)
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (languageSetting == "de") "Umbenennen" else "Rename") },
                                    leadingIcon = { Icon(Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.primary) },
                                    onClick = {
                                        selectedItemForMenu = null
                                        itemToRename = f
                                        renameInputText = f.name
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (languageSetting == "de") "Löschen" else "Delete", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        selectedItemForMenu = null
                                        itemToDelete = f
                                    }
                                )
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = Color.Gray.copy(alpha = 0.1f))
                }
            }
            if (isLoading || isOperating) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                }
            }

            if (itemToDelete != null) {
                val targetFile = itemToDelete!!
                val isDir = targetFile.type == "dir"
                val isDe = languageSetting == "de"

                val titleText = if (isDe) {
                    if (isDir) "Ordner löschen" else "Datei löschen"
                } else {
                    if (isDir) "Delete folder" else "Delete file"
                }

                val bodyText = if (isDe) {
                    if (isDir) "Möchtest du den Ordner wirklich löschen?"
                    else "Möchtest du die Datei wirklich löschen?"
                } else {
                    if (isDir) "Do you really want to delete the folder?"
                    else "Do you really want to delete the file?"
                }

                AlertDialog(
                    onDismissRequest = { itemToDelete = null },
                    title = { Text(titleText) },
                    text = { Text(bodyText) },
                    confirmButton = {
                        Button(
                            onClick = {
                                itemToDelete = null
                                isOperating = true
                                scope.launch {
                                    if (targetFile.type == "dir") {
                                        deleteFolderFromPlatform(token, repo.owner, repo.name, platform, targetFile.path, selectedBranch, languageSetting)
                                    } else {
                                        deleteFileFromPlatform(token, repo.owner, repo.name, platform, targetFile.path, targetFile.sha, selectedBranch, languageSetting)
                                    }
                                    refreshFiles()
                                    isOperating = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(if (isDe) "Ja, löschen" else "Yes, delete")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { itemToDelete = null }) {
                            Text(t("cancel", languageSetting))
                        }
                    }
                )
            }

            if (itemToRename != null) {
                val targetFile = itemToRename!!
                AlertDialog(
                    onDismissRequest = { itemToRename = null },
                    title = { Text(if (languageSetting == "de") "Umbenennen" else "Rename") },
                    text = {
                        OutlinedTextField(
                            value = renameInputText,
                            onValueChange = { renameInputText = it },
                            singleLine = true,
                            label = { Text(if (languageSetting == "de") "Neuer Name" else "New Name") }
                        )
                    },
                    confirmButton = {
                        Button(onClick = {
                            val newName = renameInputText.trim()
                            itemToRename = null
                            if (newName.isNotBlank() && newName != targetFile.name) {
                                isOperating = true
                                scope.launch {
                                    val parentPath = if (currentPath.isEmpty()) "" else "$currentPath/"
                                    val newPath = "$parentPath$newName"
                                    if (targetFile.type == "dir") {
                                        renameFolderFromPlatform(token, repo.owner, repo.name, platform, targetFile.path, newPath, selectedBranch, languageSetting)
                                    } else {
                                        renameFileFromPlatform(token, repo.owner, repo.name, platform, targetFile.path, targetFile.sha, newPath, selectedBranch, languageSetting)
                                    }
                                    refreshFiles()
                                    isOperating = false
                                }
                            }
                        }) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { itemToRename = null }) {
                            Text(t("cancel", languageSetting))
                        }
                    }
                )
            }

            if (showCreateChoiceDialog) {
                AlertDialog(
                    onDismissRequest = { showCreateChoiceDialog = false },
                    title = { Text(if (languageSetting == "de") "Erstellen" else "Create") },
                    text = {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        showCreateChoiceDialog = false
                                        showCreateFileDialog = true
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (languageSetting == "de") "Datei" else "File",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        showCreateChoiceDialog = false
                                        showCreateFolderDialog = true
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (languageSetting == "de") "Ordner" else "Folder",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showCreateChoiceDialog = false }) {
                            Text(t("cancel", languageSetting))
                        }
                    }
                )
            }

            if (showCreateFolderDialog) {
                AlertDialog(
                    onDismissRequest = { showCreateFolderDialog = false },
                    title = { Text(if (languageSetting == "de") "Neuen Ordner erstellen" else "Create new folder") },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = newFolderNameInput,
                                onValueChange = { newFolderNameInput = it },
                                singleLine = true,
                                label = { Text(if (languageSetting == "de") "Ordnername" else "Folder name") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val folderName = newFolderNameInput.trim().removeSuffix("/")
                                if (folderName.isNotBlank()) {
                                    showCreateFolderDialog = false
                                    newFolderNameInput = ""
                                    isOperating = true
                                    scope.launch {
                                        val parentPath = if (currentPath.isEmpty()) "" else "$currentPath/"
                                        val fullPath = "$parentPath$folderName/.gitkeep"
                                        val base64Empty = Base64.encodeToString("".toByteArray(), Base64.NO_WRAP)
                                        uploadFileToPlatform(token, repo.owner, repo.name, fullPath, base64Empty, platform, languageSetting, selectedBranch)
                                        refreshFiles()
                                        isOperating = false
                                    }
                                }
                            }
                        ) {
                            Text(if (languageSetting == "de") "Erstellen" else "Create")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showCreateFolderDialog = false
                                newFolderNameInput = ""
                            }
                        ) {
                            Text(t("cancel", languageSetting))
                        }
                    }
                )
            }

            if (showCreateFileDialog) {
                AlertDialog(
                    onDismissRequest = { showCreateFileDialog = false },
                    title = { Text(if (languageSetting == "de") "Neue Datei erstellen" else "Create new file") },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = newFileNameInput,
                                onValueChange = { newFileNameInput = it },
                                singleLine = true,
                                label = { Text(if (languageSetting == "de") "Dateiname" else "Filename") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val fullFileName = newFileNameInput.trim()
                                if (fullFileName.isNotBlank()) {
                                    showCreateFileDialog = false
                                    newFileNameInput = ""
                                    isOperating = true
                                    scope.launch {
                                        val parentPath = if (currentPath.isEmpty()) "" else "$currentPath/"
                                        val fullPath = "$parentPath$fullFileName"
                                        val base64Empty = Base64.encodeToString("".toByteArray(), Base64.NO_WRAP)
                                        uploadFileToPlatform(token, repo.owner, repo.name, fullPath, base64Empty, platform, languageSetting, selectedBranch)
                                        refreshFiles()
                                        isOperating = false
                                    }
                                }
                            }
                        ) {
                            Text(if (languageSetting == "de") "Erstellen" else "Create")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showCreateFileDialog = false
                                newFileNameInput = ""
                            }
                        ) {
                            Text(t("cancel", languageSetting))
                        }
                    }
                )
            }

            if (uploadQueue.isNotEmpty() && currentUploadIndex < uploadQueue.size) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .align(Alignment.BottomStart),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uploadStatusMessage.isNotEmpty()) {
                                Icon(Icons.Default.Error, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentUploadName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = uploadStatusMessage,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            } else {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(32.dp)) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(32.dp),
                                        strokeWidth = 16.dp,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                        trackColor = Color.Transparent,
                                        progress = { 1f }
                                    )
                                    CircularProgressIndicator(
                                        progress = { currentUploadProgress },
                                        modifier = Modifier.size(32.dp),
                                        strokeWidth = 16.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = Color.Transparent
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentUploadName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = currentUploadSpeed,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (currentUploadProgress >= 0.95f) {
                                            Text(
                                                text = "• " + t("finishing", languageSetting),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            if (uploadQueue.size > 1) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${currentUploadIndex + 1}/${uploadQueue.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun isVideoOrGifFile(name: String): Boolean {
    val ext = name.substringAfterLast(".", "").lowercase()
    return listOf("mp4", "gif", "mkv", "mov", "avi", "3gp", "webm").contains(ext)
}

private fun isImageFile(name: String): Boolean {
    val ext = name.substringAfterLast(".", "").lowercase()
    return listOf("png", "jpg", "jpeg", "webp", "bmp", "ico", "svg").contains(ext)
}

@Composable
fun VideoPlayerComponent(url: String, modifier: Modifier = Modifier) {
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }

    LaunchedEffect(controlsVisible) {
        if (controlsVisible) {
            delay(3000)
            controlsVisible = false
        }
    }

    var isVideoBuffering by remember { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { controlsVisible = !controlsVisible },
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { context ->
                VideoView(context).apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        setAudioFocusRequest(AudioManager.AUDIOFOCUS_GAIN)
                    }
                    setOnPreparedListener { mp ->
                        mp.setScreenOnWhilePlaying(true)
                        isVideoBuffering = false
                        mp.start()
                        isPlaying = true
                    }
                    setOnInfoListener { _, what, _ ->
                        if (what == 701) {
                            isVideoBuffering = true
                        } else if (what == 702) {
                            isVideoBuffering = false
                        }
                        false
                    }
                    setVideoPath(url)
                    setOnCompletionListener { mp ->
                        mp.start()
                    }
                    videoViewRef = this
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { view -> }
        )

        if (isVideoBuffering) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(48.dp), strokeCap = StrokeCap.Round, trackColor = Color.White.copy(alpha = 0.2f))
        }

        if (controlsVisible && !isVideoBuffering) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { controlsVisible = !controlsVisible },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(enabled = false) { }
                ) {
                    IconButton(
                        onClick = {
                            videoViewRef?.let {
                                val newPos = (it.currentPosition - 5000).coerceAtLeast(0)
                                it.seekTo(newPos)
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.FastRewind, contentDescription = "Skip Backward", modifier = Modifier.size(28.dp), tint = Color.White)
                    }

                    IconButton(
                        onClick = {
                            videoViewRef?.let {
                                if (it.isPlaying) {
                                    it.pause()
                                    isPlaying = false
                                } else {
                                    it.start()
                                    isPlaying = true
                                }
                            }
                        },
                        modifier = Modifier.size(64.dp),
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(40.dp),
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            videoViewRef?.let {
                                val newPos = (it.currentPosition + 5000).coerceAtMost(it.duration)
                                it.seekTo(newPos)
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.FastForward, contentDescription = "Skip Forward", modifier = Modifier.size(28.dp), tint = Color.White)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeEditorScreen(repo: SimpleRepo, file: ProjectFile, token: String, platform: String, onBack: () -> Unit, languageSetting: String, branch: String? = null) {
    if (isImageFile(file.name)) {
        val imageUrl = file.downloadUrl ?: ""
        if (imageUrl.isNotBlank()) {
            ImageZoomScreen(imageUrl = imageUrl, onDismiss = onBack)
        }
        return
    }

    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    val editorBackground = MaterialTheme.colorScheme.surface
    val gutterBackground = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val gutterText = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val textColor = MaterialTheme.colorScheme.onSurface
    val separatorLine = MaterialTheme.colorScheme.outlineVariant
    val accentColor = MaterialTheme.colorScheme.primary

    BackHandler { onBack() }

    LaunchedEffect(Unit) {
        if (!isVideoOrGifFile(file.name)) {
            text = fetchFileContent(token, repo.owner, repo.name, file.path, platform, branch) ?: ""
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(file.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textColor)
                            }
                            Text(file.path, fontSize = 10.sp, color = gutterText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = textColor)
                    }
                },
                actions = {
                    if (isSaving) {
                        CircularProgressIndicator(Modifier.size(24.dp), color = accentColor, strokeWidth = 2.5.dp, strokeCap = StrokeCap.Round, trackColor = accentColor.copy(alpha = 0.2f))
                    } else if (!isImageFile(file.name) && !isVideoOrGifFile(file.name)) {
                        TextButton(onClick = {
                            isSaving = true
                            scope.launch {
                                if (updateFileOnPlatform(token, repo.owner, repo.name, file.path, text, file.sha, platform, languageSetting, branch)) {
                                    onBack()
                                } else {
                                    isSaving = false
                                }
                            }
                        }) {
                            Text(t("save", languageSetting).uppercase(), color = accentColor, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().background(editorBackground), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accentColor, strokeCap = StrokeCap.Round, trackColor = accentColor.copy(alpha = 0.2f))
            }
        } else {
            val verticalScrollState = rememberScrollState()
            val horizontalScrollState = rememberScrollState()
            val lines = text.lines()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(editorBackground)
            ) {
                if (isVideoOrGifFile(file.name)) {
                    val videoUrl = file.downloadUrl ?: ""
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        VideoPlayerComponent(url = videoUrl)
                    }
                } else if (isImageFile(file.name)) {
                    val imageUrl = file.downloadUrl ?: ""
                    if (imageUrl.isNotBlank()) {
                        ImageZoomScreen(imageUrl = imageUrl, onDismiss = { onBack() })
                    }
                } else {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .background(gutterBackground)
                                .verticalScroll(verticalScrollState)
                                .padding(top = 12.dp, bottom = 100.dp, start = 8.dp, end = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            lines.indices.forEach { i ->
                                Text(
                                    text = (i + 1).toString(),
                                    fontSize = 12.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    color = gutterText,
                                    style = androidx.compose.ui.text.TextStyle(lineHeight = 20.sp),
                                    modifier = Modifier.height(20.dp)
                                )
                            }
                        }

                        Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(separatorLine))

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(verticalScrollState)
                                .horizontalScroll(horizontalScrollState)
                                .padding(top = 12.dp, bottom = 100.dp, start = 8.dp, end = 100.dp)
                        ) {
                            BasicTextField(
                                value = text,
                                onValueChange = { text = it },
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    color = textColor,
                                    lineHeight = 20.sp
                                ),
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(accentColor),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceCodeBrowserScreen(
    app: OpenSourceApp,
    token: String,
    onBack: () -> Unit,
    onFileClick: (ProjectFile) -> Unit,
    languageSetting: String,
    selectedBranch: String?,
    onBranchChange: (String) -> Unit
) {
    val context = LocalContext.current; val scope = rememberCoroutineScope()
    var currentPath by remember { mutableStateOf("") }
    var files by remember { mutableStateOf<List<ProjectFile>>(emptyList()) }; var isLoading by remember { mutableStateOf(true) }

    var branches by remember { mutableStateOf<List<String>>(emptyList()) }
    var showBranchDropdown by remember { mutableStateOf(false) }

    var lastFetchedParams by remember { mutableStateOf<Pair<String, String?>?>(null) }

    fun refreshFiles() {
        if (currentPath == lastFetchedParams?.first && selectedBranch == lastFetchedParams?.second) return
        isLoading = true
        scope.launch {
            files = fetchFilesFromPlatform(token, app.owner, app.name, app.platform, currentPath, selectedBranch)
            lastFetchedParams = currentPath to selectedBranch
            isLoading = false
        }
    }

    LaunchedEffect(app) {
        scope.launch {
            val repoInfo = fetchSingleRepoInfo(app.owner, app.name, token, app.platform)
            val b = fetchBranches(token, app.owner, app.name, app.platform)
            branches = b
            if (selectedBranch == null) {
                onBranchChange(repoInfo?.defaultBranch ?: (if (b.contains("main")) "main" else if (b.contains("master")) "master" else b.firstOrNull() ?: "main"))
            }
        }
    }

    LaunchedEffect(currentPath, selectedBranch) { refreshFiles() }

    BackHandler {
        if (currentPath.isEmpty()) onBack()
        else {
            val parts = currentPath.split("/")
            currentPath = if (parts.size <= 1) "" else parts.dropLast(1).joinToString("/")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(app.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (currentPath.isNotEmpty()) Text(currentPath, fontSize = 10.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentPath.isEmpty()) onBack()
                        else {
                            val parts = currentPath.split("/")
                            currentPath = if (parts.size <= 1) "" else parts.dropLast(1).joinToString("/")
                        }
                    }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, t("cancel", languageSetting)) }
                },
                actions = {
                    Box {
                        TextButton(onClick = { showBranchDropdown = true }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountTree, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(selectedBranch ?: t("loading", languageSetting), fontSize = 14.sp)
                                Icon(Icons.Default.ArrowDropDown, null)
                            }
                        }
                        DropdownMenu(expanded = showBranchDropdown, onDismissRequest = { showBranchDropdown = false }) {
                            branches.forEach { b ->
                                DropdownMenuItem(
                                    text = { Text(b) },
                                    onClick = {
                                        onBranchChange(b)
                                        showBranchDropdown = false
                                    },
                                    leadingIcon = { Icon(Icons.Default.AccountTree, null, modifier = Modifier.size(18.dp)) }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(Modifier.fillMaxSize()) {
                items(files) { f ->
                    ListItem(
                        headlineContent = { Text(f.name) },
                        leadingContent = { Icon(if (f.type == "dir") Icons.Default.Folder else Icons.Default.Description, null, tint = if (f.type == "dir") Color.Cyan else Color.Gray) },
                        modifier = Modifier.clickable {
                            if (f.type == "dir") currentPath = f.path
                            else onFileClick(f)
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = Color.Gray.copy(alpha = 0.1f))
                }
            }
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceCodeViewerScreen(
    app: OpenSourceApp,
    file: ProjectFile,
    token: String,
    onBack: () -> Unit,
    languageSetting: String,
    branch: String? = null
) {
    if (isImageFile(file.name)) {
        val imageUrl = file.downloadUrl ?: ""
        if (imageUrl.isNotBlank()) {
            ImageZoomScreen(imageUrl = imageUrl, onDismiss = onBack)
        }
        return
    }

    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    val editorBackground = MaterialTheme.colorScheme.surface
    val gutterBackground = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val gutterText = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val textColor = MaterialTheme.colorScheme.onSurface
    val separatorLine = MaterialTheme.colorScheme.outlineVariant
    val accentColor = MaterialTheme.colorScheme.primary

    BackHandler { onBack() }

    LaunchedEffect(Unit) {
        if (!isVideoOrGifFile(file.name)) {
            text = fetchFileContent(token, app.owner, app.name, file.path, app.platform, branch) ?: ""
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(file.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textColor)
                            }
                            Text(file.path, fontSize = 10.sp, color = gutterText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = textColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().background(editorBackground), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accentColor, strokeCap = StrokeCap.Round, trackColor = accentColor.copy(alpha = 0.2f))
            }
        } else {
            val verticalScrollState = rememberScrollState()
            val horizontalScrollState = rememberScrollState()
            val lines = text.lines()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(editorBackground)
            ) {
                if (isVideoOrGifFile(file.name)) {
                    val videoUrl = file.downloadUrl ?: ""
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        VideoPlayerComponent(url = videoUrl)
                    }
                } else if (isImageFile(file.name)) {
                    val imageUrl = file.downloadUrl ?: ""
                    if (imageUrl.isNotBlank()) {
                        ImageZoomScreen(imageUrl = imageUrl, onDismiss = { onBack() })
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(verticalScrollState)
                            .horizontalScroll(horizontalScrollState)
                            .padding(top = 12.dp, bottom = 100.dp, start = 16.dp, end = 16.dp)
                    ) {
                        BasicTextField(
                            value = text,
                            onValueChange = { },
                            readOnly = true,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontSize = 13.sp,
                                color = textColor,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

val httpClient = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS).build()

private suspend fun checkRepoStarred(token: String, owner: String, repo: String, platform: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val url = if (platform == "GitHub") "https://api.github.com/user/starred/$owner/$repo" else "https://codeberg.org/api/v1/user/starred/$owner/$repo"
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        httpClient.newCall(Request.Builder().url(url).addHeader("Authorization", authHeader).addHeader("User-Agent", "OpiStore").build()).execute().use { resp ->
            resp.code == 204
        }
    } catch (e: Exception) { false }
}

private suspend fun toggleRepoStar(token: String, owner: String, repo: String, platform: String, isCurrentlyStarred: Boolean): Boolean = withContext(Dispatchers.IO) {
    try {
        val url = if (platform == "GitHub") "https://api.github.com/user/starred/$owner/$repo" else "https://codeberg.org/api/v1/user/starred/$owner/$repo"
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        val req = Request.Builder().url(url).addHeader("Authorization", authHeader).addHeader("User-Agent", "OpiStore")
        if (isCurrentlyStarred) req.delete() else req.put("".toRequestBody())
        httpClient.newCall(req.build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun fetchGitHubProfile(token: String, username: String? = null): UserProfile? = withContext(Dispatchers.IO) {
    try {
        val url = if (username == null) "https://api.github.com/user" else "https://api.github.com/users/$username"
        val req = Request.Builder().url(url).addHeader("User-Agent", "OpiStore")
        if (token.isNotBlank()) req.addHeader("Authorization", "Bearer $token")
        httpClient.newCall(req.build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val json = JSONObject(resp.body?.string() ?: "")
            UserProfile(json.optString("name", ""), json.getString("login"), json.getString("avatar_url"), json.optString("bio", ""), "GitHub", json.optInt("followers", 0))
        }
    } catch (e: Exception) { null }
}

private suspend fun fetchCodebergProfile(token: String, username: String? = null): UserProfile? = withContext(Dispatchers.IO) {
    try {
        val url = if (username == null) "https://codeberg.org/api/v1/user" else "https://codeberg.org/api/v1/users/$username"
        val req = Request.Builder().url(url).addHeader("Accept", "application/json").addHeader("User-Agent", "OpiStore")
        if (token.isNotBlank()) req.addHeader("Authorization", "token $token")
        httpClient.newCall(req.build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val json = JSONObject(resp.body?.string() ?: "")
            UserProfile(json.optString("full_name", ""), json.getString("login"), json.getString("avatar_url"), json.optString("description", "").ifBlank { json.optString("biography", "") }, "Codeberg", json.optInt("followers_count", json.optInt("followers", 0)))
        }
    } catch (e: Exception) { null }
}

private suspend fun fetchGitHubReposForOwner(owner: String, token: String, isOwn: Boolean): List<SimpleRepo> = withContext(Dispatchers.IO) {
    val list = mutableListOf<SimpleRepo>()
    try {
        val url = if (isOwn) "https://api.github.com/user/repos?sort=updated&per_page=100" else "https://api.github.com/users/$owner/repos?sort=updated&per_page=100"
        val req = Request.Builder().url(url); if (token.isNotBlank()) req.addHeader("Authorization", "Bearer $token")
        httpClient.newCall(req.build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext list
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i); val ownerObj = obj.optJSONObject("owner") ?: continue
                list.add(SimpleRepo(obj.getString("name"), ownerObj.getString("login"), obj.optString("description", ""), obj.getString("html_url"), obj.optInt("stargazers_count", 0), ownerObj.optString("avatar_url", ""), obj.optString("default_branch", "main"), obj.optBoolean("private", false)))
            }
        }
    } catch (e: Exception) {}
    list
}

private suspend fun fetchSingleRepoInfo(owner: String, repo: String, token: String, platform: String): SimpleRepo? = withContext(Dispatchers.IO) {
    try {
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo" else "https://codeberg.org/api/v1/repos/$owner/$repo"
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        httpClient.newCall(Request.Builder().url(url).addHeader("Authorization", authHeader).build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val obj = JSONObject(resp.body?.string() ?: "{}")
            val ownerObj = obj.optJSONObject("owner")
            SimpleRepo(
                obj.getString("name"),
                ownerObj?.optString("login") ?: owner,
                obj.optString("description", ""),
                obj.optString("html_url", ""),
                obj.optInt("stargazers_count", 0),
                ownerObj?.optString("avatar_url") ?: "",
                obj.optString("default_branch", "main"),
                obj.optBoolean("private", false)
            )
        }
    } catch (e: Exception) { null }
}

private suspend fun fetchCodebergReposForOwner(owner: String, token: String, isOwn: Boolean): List<SimpleRepo> = withContext(Dispatchers.IO) {
    val list = mutableListOf<SimpleRepo>()
    try {
        val url = if (isOwn) "https://codeberg.org/api/v1/user/repos?sort=updated&per_page=50" else "https://codeberg.org/api/v1/users/$owner/repos?sort=updated&per_page=50"
        val req = Request.Builder().url(url).addHeader("Accept", "application/json"); if (token.isNotBlank()) req.addHeader("Authorization", "token $token")
        httpClient.newCall(req.build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext list
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i); val ownerObj = obj.optJSONObject("owner") ?: continue
                list.add(SimpleRepo(obj.getString("name"), ownerObj.getString("login"), obj.optString("description", ""), obj.getString("html_url"), obj.optInt("stargazers_count", 0), ownerObj.optString("avatar_url", ""), obj.optString("default_branch", "main"), obj.optBoolean("private", false)))
            }
        }
    } catch (e: Exception) {}
    list
}

private suspend fun fetchUserRepos(token: String, url: String): List<SimpleRepo> = withContext(Dispatchers.IO) {
    val list = mutableListOf<SimpleRepo>()
    try {
        val req = Request.Builder().url("$url?sort=updated&per_page=20").addHeader("Authorization", "Bearer $token").addHeader("Accept", "application/json").build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext list
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i); val owner = obj.optJSONObject("owner") ?: continue
                list.add(SimpleRepo(obj.getString("name"), owner.getString("login"), obj.optString("description", ""), obj.getString("html_url"), obj.optInt("stargazers_count", 0), owner.optString("avatar_url", ""), obj.optString("default_branch", "main"), obj.optBoolean("private", false)))
            }
        }
    } catch (e: Exception) {}
    list
}

private suspend fun updateGitHubProfile(token: String, newName: String, newBio: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val body = JSONObject().apply { put("name", newName); put("bio", newBio) }.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url("https://api.github.com/user").patch(body).addHeader("Authorization", "Bearer $token").build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun updateCodebergProfile(token: String, newName: String, newBio: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val body = JSONObject().apply { put("full_name", newName); put("description", newBio) }.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url("https://codeberg.org/api/v1/user/settings").patch(body).addHeader("Authorization", "token $token").addHeader("Accept", "application/json").build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun searchMultiSourceApps(query: String, ghToken: String, cbToken: String): List<OpenSourceApp> = coroutineScope {
    val gh = async(Dispatchers.IO) { searchGitHub(query, ghToken) }
    val cb = async(Dispatchers.IO) { searchCodeberg(query, cbToken) }
    val all = (gh.await() + cb.await()).distinctBy { it.id }
    all.map { app ->
        async(Dispatchers.IO) {
            val releases = fetchReleasesForApp(app, ghToken, cbToken)
            if (releases.isNotEmpty()) app.copy(preFetchedReleases = releases) else null
        }
    }.awaitAll().filterNotNull()
}

private suspend fun searchGitHub(query: String, token: String): List<OpenSourceApp> = withContext(Dispatchers.IO) {
    val list = mutableListOf<OpenSourceApp>()
    try {
        val req = Request.Builder().url("https://api.github.com/search/repositories?q=$query+in:name,description&sort=stars&per_page=15")
        if (token.isNotBlank()) req.addHeader("Authorization", "Bearer $token")
        httpClient.newCall(req.build()).execute().use { resp ->
            val items = JSONObject(resp.body?.string() ?: "").optJSONArray("items") ?: return@withContext list
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i); val owner = item.getJSONObject("owner")
                list.add(OpenSourceApp(id = "${owner.getString("login")}/${item.getString("name")}", name = item.getString("name"), owner = owner.getString("login"), platform = "GitHub", description = item.optString("description", ""), repoUrl = item.getString("html_url"), avatarUrl = owner.getString("avatar_url")))
            }
        }
    } catch (e: Exception) {}
    list
}

private suspend fun searchCodeberg(query: String, token: String): List<OpenSourceApp> = withContext(Dispatchers.IO) {
    val list = mutableListOf<OpenSourceApp>()
    try {
        val req = Request.Builder().url("https://codeberg.org/api/v1/repos/search?q=$query&limit=10")
        if (token.isNotBlank()) req.addHeader("Authorization", "token $token")
        httpClient.newCall(req.build()).execute().use { resp ->
            val items = JSONObject(resp.body?.string() ?: "").optJSONArray("data") ?: return@withContext list
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i); val owner = item.getJSONObject("owner")
                list.add(OpenSourceApp(id = "${owner.getString("login")}/${item.getString("name")}", name = item.getString("name"), owner = owner.getString("login"), platform = "Codeberg", description = item.optString("description", ""), repoUrl = item.getString("html_url"), avatarUrl = owner.getString("avatar_url")))
            }
        }
    } catch (e: Exception) {}
    list
}

fun selectReleaseByChannel(releases: List<AppRelease>, releaseChannel: String): AppRelease? {
    if (releases.isEmpty()) return null
    return when (releaseChannel) {
        "Stable" -> releases.firstOrNull { !it.isPreRelease } ?: releases.firstOrNull()
        "Pre-Release" -> releases.firstOrNull { it.isPreRelease } ?: releases.firstOrNull()
        else -> releases.firstOrNull()
    }
}

fun selectBestAssetForDevice(assets: List<AppRelease>): AppRelease? {
    if (assets.isEmpty()) return null
    if (assets.size == 1) return assets.first()

    val supportedAbis = android.os.Build.SUPPORTED_ABIS.toList().filter { it.isNotBlank() }

    for (abi in supportedAbis) {
        val matching = assets.filter { assetMatchesAbi(it.assetName, abi) }
        if (matching.isNotEmpty()) {
            return matching.random()
        }
    }

    val universalKeywords = listOf("universal", "fat", "all-abi", "all")
    val universalAssets = assets.filter { asset ->
        val name = asset.assetName.lowercase()
        universalKeywords.any { kw ->
            name == kw || name.contains("-$kw") || name.contains("_$kw") || name.contains("$kw-") || name.contains("${kw}_") || name.contains("$kw.")
        }
    }
    if (universalAssets.isNotEmpty()) {
        return universalAssets.random()
    }

    val archKeywords = listOf("arm", "aarch64", "v8a", "v7a", "x86", "x64", "mips")
    val neutralAssets = assets.filter { asset ->
        val name = asset.assetName.lowercase()
        archKeywords.none { kw -> name.contains(kw) }
    }
    if (neutralAssets.isNotEmpty()) {
        return neutralAssets.random()
    }

    return assets.random()
}

fun assetMatchesAbi(assetName: String, abi: String): Boolean {
    val name = assetName.lowercase()
    val abiLower = abi.lowercase()

    return when {
        abiLower.contains("arm64") || abiLower.contains("aarch64") -> {
            name.contains("arm64") || name.contains("arm-64") || name.contains("arm_64") ||
                    name.contains("aarch64") || name.contains("v8a")
        }
        abiLower.contains("v7a") || abiLower.contains("armeabi") || abiLower == "arm" -> {
            (name.contains("v7a") || name.contains("armeabi") || name.contains("armv7") ||
                    name.contains("arm-v7") || name.contains("arm_v7") || name.contains("arm32") ||
                    (name.contains("arm") && !name.contains("64"))) &&
                    !name.contains("arm64") && !name.contains("arm-64") && !name.contains("arm_64") &&
                    !name.contains("aarch64") && !name.contains("v8a")
        }
        abiLower.contains("x86_64") || abiLower == "x64" -> {
            (name.contains("x86_64") || name.contains("x86-64") || name.contains("x64")) &&
                    !name.contains("arm64")
        }
        abiLower.contains("x86") -> {
            name.contains("x86") && !name.contains("x86_64") && !name.contains("x86-64") && !name.contains("x64")
        }
        else -> false
    }
}

private suspend fun fetchReleasesForApp(app: OpenSourceApp, ghToken: String, cbToken: String): List<AppRelease> = withContext(Dispatchers.IO) {
    if (app.platform == "GitHub") fetchGitHubReleases(app.owner, app.name, ghToken) else fetchCodebergReleases(app.owner, app.name, cbToken)
}

private suspend fun fetchRepoStats(app: OpenSourceApp, token: String): RepoStats? = withContext(Dispatchers.IO) {
    try {
        val ownerEnc = java.net.URLEncoder.encode(app.owner, "UTF-8")
        val nameEnc = java.net.URLEncoder.encode(app.name, "UTF-8")
        val url = if (app.platform == "GitHub") "https://api.github.com/repos/$ownerEnc/$nameEnc" else "https://codeberg.org/api/v1/repos/$ownerEnc/$nameEnc"
        val req = Request.Builder().url(url).addHeader("User-Agent", "OpiStore")
        if (token.isNotBlank()) req.addHeader("Authorization", if (app.platform == "GitHub") "Bearer $token" else "token $token")
        httpClient.newCall(req.build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val json = JSONObject(resp.body?.string() ?: "")
            RepoStats(
                stars = json.optInt(if (app.platform == "GitHub") "stargazers_count" else "stars_count", 0),
                forks = json.optInt("forks_count", 0),
                watchers = json.optInt(if (app.platform == "GitHub") "subscribers_count" else "watchers_count", 0),
                language = json.optString("language", "Unknown"),
                createdAt = json.optString("created_at", "")
            )
        }
    } catch (e: Exception) { null }
}

internal suspend fun fetchGitHubReleases(owner: String, repo: String, token: String): List<AppRelease> = withContext(Dispatchers.IO) {
    val list = mutableListOf<AppRelease>()
    try {
        val req = Request.Builder().url("https://api.github.com/repos/$owner/$repo/releases?per_page=100")
        if (token.isNotBlank()) req.addHeader("Authorization", "Bearer $token")
        httpClient.newCall(req.build()).execute().use { resp ->
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) {
                val rel = arr.getJSONObject(i); val assets = rel.optJSONArray("assets") ?: continue
                for (a in 0 until assets.length()) {
                    val asset = assets.getJSONObject(a)
                    if (asset.getString("name").endsWith(".apk")) { list.add(AppRelease(rel.getString("tag_name"), asset.getString("browser_download_url"), rel.getBoolean("prerelease"), rel.optString("body", ""), asset.optInt("download_count", 0), asset.getString("name"))) }
                }
            }
        }
    } catch (e: Exception) {}
    list
}

internal suspend fun fetchCodebergReleases(owner: String, repo: String, token: String): List<AppRelease> = withContext(Dispatchers.IO) {
    val list = mutableListOf<AppRelease>()
    try {
        val req = Request.Builder().url("https://codeberg.org/api/v1/repos/$owner/$repo/releases?limit=100")
        if (token.isNotBlank()) req.addHeader("Authorization", "token $token")
        httpClient.newCall(req.build()).execute().use { resp ->
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) {
                val rel = arr.getJSONObject(i); val assets = rel.optJSONArray("assets") ?: continue
                for (a in 0 until assets.length()) {
                    val asset = assets.getJSONObject(a)
                    if (asset.getString("name").endsWith(".apk")) { list.add(AppRelease(rel.getString("tag_name"), asset.getString("browser_download_url"), rel.getBoolean("prerelease"), rel.optString("body", ""), asset.optInt("download_count", 0), asset.getString("name"))) }
                }
            }
        }
    } catch (e: Exception) {}
    list
}


private suspend fun fetchDetailedReleases(owner: String, repo: String, token: String, platform: String): List<FullRelease> = withContext(Dispatchers.IO) {
    val list = mutableListOf<FullRelease>()
    try {
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/releases?per_page=100" else "https://codeberg.org/api/v1/repos/$owner/$repo/releases?limit=100"
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        httpClient.newCall(Request.Builder().url(url).addHeader("Authorization", authHeader).build()).execute().use { resp ->
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) {
                val rel = arr.getJSONObject(i)
                val assetsArr = rel.optJSONArray("assets") ?: JSONArray()
                val assets = mutableListOf<ReleaseAsset>()
                for (a in 0 until assetsArr.length()) {
                    val asset = assetsArr.getJSONObject(a)
                    assets.add(ReleaseAsset(asset.getString("id"), asset.getString("name"), asset.optString("browser_download_url", ""), asset.optLong("size", 0), asset.optInt("download_count", 0)))
                }
                list.add(FullRelease(rel.getString("id"), rel.getString("tag_name"), rel.optString("name", ""), rel.optString("body", ""), rel.optBoolean("prerelease", false), assets, rel.optString("html_url", "")))
            }
        }
    } catch (e: Exception) {}
    list
}

private suspend fun createRelease(owner: String, repo: String, token: String, platform: String, tagName: String, name: String, body: String = "", isPreRelease: Boolean = false): FullRelease? = withContext(Dispatchers.IO) {
    try {
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/releases" else "https://codeberg.org/api/v1/repos/$owner/$repo/releases"
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        val json = JSONObject()
            .put("tag_name", tagName)
            .put("name", name)
            .put("title", name)
            .put("body", body)
            .put("draft", false)
            .put("prerelease", isPreRelease)
        val bodyReq = json.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url(url).post(bodyReq).addHeader("Authorization", authHeader).build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val respStr = resp.body?.string() ?: return@withContext null
            val rel = JSONObject(respStr)
            val assets = mutableListOf<ReleaseAsset>()
            val assetsArr = rel.optJSONArray("assets")
            if (assetsArr != null) {
                for (a in 0 until assetsArr.length()) {
                    val asset = assetsArr.getJSONObject(a)
                    assets.add(ReleaseAsset(asset.getString("id"), asset.getString("name"), asset.optString("browser_download_url", ""), asset.optLong("size", 0), asset.optInt("download_count", 0)))
                }
            }
            FullRelease(
                id = rel.getString("id"),
                tagName = rel.getString("tag_name"),
                name = rel.optString("name", rel.optString("title", name)),
                body = rel.optString("body", body),
                isPreRelease = rel.optBoolean("prerelease", isPreRelease),
                assets = assets,
                htmlUrl = rel.optString("html_url", "")
            )
        }
    } catch (e: Exception) { null }
}

private suspend fun updateRelease(owner: String, repo: String, token: String, platform: String, releaseId: String, tagName: String, name: String, body: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/releases/$releaseId" else "https://codeberg.org/api/v1/repos/$owner/$repo/releases/$releaseId"
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        val json = JSONObject().put("tag_name", tagName).put("name", name).put("body", body)
        val bodyReq = json.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url(url).patch(bodyReq).addHeader("Authorization", authHeader).build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun deleteRelease(owner: String, repo: String, token: String, platform: String, releaseId: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/releases/$releaseId" else "https://codeberg.org/api/v1/repos/$owner/$repo/releases/$releaseId"
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        httpClient.newCall(Request.Builder().url(url).delete().addHeader("Authorization", authHeader).build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun deleteReleaseAsset(owner: String, repo: String, token: String, platform: String, assetId: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/releases/assets/$assetId" else "https://codeberg.org/api/v1/repos/$owner/$repo/releases/assets/$assetId"
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        httpClient.newCall(Request.Builder().url(url).delete().addHeader("Authorization", authHeader).build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun uploadReleaseAsset(owner: String, repo: String, token: String, platform: String, releaseId: String, fileName: String, fileBytes: ByteArray): Boolean = withContext(Dispatchers.IO) {
    try {
        val uploadUrl = if (platform == "GitHub") {
            "https://uploads.github.com/repos/$owner/$repo/releases/$releaseId/assets?name=$fileName"
        } else {
            "https://codeberg.org/api/v1/repos/$owner/$repo/releases/$releaseId/assets?name=$fileName"
        }
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        val bodyReq = fileBytes.toRequestBody("application/octet-stream".toMediaType())
        httpClient.newCall(Request.Builder().url(uploadUrl).post(bodyReq).addHeader("Authorization", authHeader).build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}


private suspend fun fetchAppFromUrl(url: String, ghToken: String, cbToken: String): OpenSourceApp? = withContext(Dispatchers.IO) {
    try {
        if (url.contains("github.com")) {
            val parts = url.substringAfter("github.com/").split("/").filter { it.isNotBlank() }
            if (parts.size >= 2) {
                val req = Request.Builder().url("https://api.github.com/repos/${parts[0]}/${parts[1]}")
                if (ghToken.isNotBlank()) req.addHeader("Authorization", "Bearer $ghToken")
                httpClient.newCall(req.build()).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val json = JSONObject(resp.body?.string() ?: "")
                    return@withContext OpenSourceApp("${parts[0]}/${parts[1]}", json.getString("name"), parts[0], "GitHub", json.optString("description", ""), json.getString("html_url"), json.getJSONObject("owner").getString("avatar_url"))
                }
            }
        } else if (url.contains("codeberg.org")) {
            val parts = url.substringAfter("codeberg.org/").split("/").filter { it.isNotBlank() }
            if (parts.size >= 2) {
                val req = Request.Builder().url("https://codeberg.org/api/v1/repos/${parts[0]}/${parts[1]}")
                if (cbToken.isNotBlank()) req.addHeader("Authorization", "token $cbToken")
                httpClient.newCall(req.build()).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val json = JSONObject(resp.body?.string() ?: "")
                    return@withContext OpenSourceApp("${parts[0]}/${parts[1]}", json.getString("name"), parts[0], "Codeberg", json.optString("description", ""), json.getString("html_url"), json.getJSONObject("owner").getString("avatar_url"))
                }
            }
        }
    } catch (e: Exception) {}
    null
}

private suspend fun downloadApk(context: Context, fileName: String, url: String, token: String, languageSetting: String, onProgress: (String) -> Unit): File? = withContext(Dispatchers.IO) {
    try {
        val req = Request.Builder().url(url); if (token.isNotBlank() && url.startsWith("https://api.github.com")) req.addHeader("Authorization", "Bearer $token")
        httpClient.newCall(req.build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
            val body = resp.body ?: return@withContext null
            body.byteStream().use { input -> file.outputStream().use { out ->
                val buf = ByteArray(8 * 1024); var total = 0L; var read = input.read(buf); val len = body.contentLength()
                while (read >= 0) { out.write(buf, 0, read); total += read; withContext(Dispatchers.Main) { if (len > 0) onProgress("${(total * 100 / len).toInt()}%") else onProgress("${total / 1024 / 1024}${t("mb_loaded", languageSetting)}") }; read = input.read(buf) }
            } }
            withContext(Dispatchers.Main) { onProgress("100%") }
            getFullApkIcon(context, file)
            return@withContext file
        }
    } catch (e: Exception) { null }
}

data class ParsedApkFile(val platform: String, val owner: String, val appName: String, val version: String)

private fun parseApkFileName(fileName: String): ParsedApkFile {
    val nameWithoutExt = fileName.removeSuffix(".apk")
    val parts = nameWithoutExt.split("_")
    if (parts.size < 4) {
        return ParsedApkFile(
            platform = parts.getOrNull(0) ?: "",
            owner = parts.getOrNull(1) ?: "",
            appName = parts.getOrNull(2) ?: nameWithoutExt,
            version = parts.getOrNull(3) ?: ""
        )
    }
    val platform = parts[0]
    val owner = parts[1]

    var versionStartIdx = -1
    for (i in 2 until parts.size) {
        val p = parts[i]
        if (p.matches(Regex("(?i)^v?\\d.*"))) {
            versionStartIdx = i
            break
        }
    }

    val appName: String
    val version: String
    if (versionStartIdx > 2) {
        appName = parts.subList(2, versionStartIdx).joinToString("_")
        version = parts.subList(versionStartIdx, parts.size).joinToString("_")
    } else if (versionStartIdx == 2) {
        appName = parts[2]
        version = parts.subList(3, parts.size).joinToString("_")
    } else {
        appName = parts.subList(2, parts.size - 1).joinToString("_")
        version = parts.last()
    }

    return ParsedApkFile(platform, owner, appName, version)
}

private fun installApk(context: Context, file: File) {
    val pm = context.packageManager
    val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
    val info = pm.getPackageArchiveInfo(file.absolutePath, 0)

    if (info != null) {
        val packageName = info.packageName

        val autoAddApps = prefs.getBoolean("AUTO_ADD_INSTALLED_APPS", true)
        val fileName = file.name
        val parsed = parseApkFileName(fileName)
        if (autoAddApps && parsed.platform.isNotBlank() && parsed.owner.isNotBlank() && parsed.appName.isNotBlank()) {
            val metaMapping = prefs.getStringSet("INSTALLED_APPS_META", emptySet())?.toMutableSet() ?: mutableSetOf()
            metaMapping.removeAll { it.startsWith("$packageName|") }
            metaMapping.add("$packageName|${parsed.platform}|${parsed.owner}|${parsed.appName}")
            prefs.edit().putStringSet("INSTALLED_APPS_META", metaMapping).apply()
        }

        if (prefs.getBoolean("AUTO_DELETE_APK", false)) {
            val mapping = prefs.getStringSet("APK_DELETE_MAPPING", emptySet())?.toMutableSet() ?: mutableSetOf()
            mapping.add("$packageName|${file.absolutePath}")
            prefs.edit().putStringSet("APK_DELETE_MAPPING", mapping).apply()
        }
    }

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    context.startActivity(Intent(Intent.ACTION_VIEW).apply { setDataAndType(uri, "application/vnd.android.package-archive"); flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK })
}

private fun isApkValid(context: Context, file: File): Boolean {
    return try {
        context.packageManager.getPackageArchiveInfo(file.absolutePath, 0) != null
    } catch (e: Exception) { false }
}



private val apkIconMemoryCache = android.util.LruCache<String, Drawable>(100)
private val fullApkIconMemoryCache = android.util.LruCache<String, Drawable>(50)

@Composable
private fun rememberPersistentAvatarModel(context: Context, fileName: String): Any? {
    val (url, key) = remember(fileName) {
        val parts = fileName.removeSuffix(".apk").split("_")
        val platform = parts.getOrNull(0)
        val owner = parts.getOrNull(1) ?: ""
        when (platform) {
            "GitHub" -> if (owner.isNotBlank()) Pair("https://github.com/$owner.png", "github_avatar_$owner") else Pair(null, null)
            "Codeberg" -> Pair("https://codeberg.org/assets/img/logo.png", "codeberg_logo")
            else -> Pair(null, null)
        }
    }
    if (url.isNullOrBlank() || key.isNullOrBlank()) return null

    val localFile = remember(key) { getLocalCachedLogoFile(context, key) }
    LaunchedEffect(url, key) {
        withContext(Dispatchers.IO) {
            ensureLogoCached(context, url, key)
        }
    }
    return if (localFile.exists() && localFile.length() > 0L) localFile else url
}

private fun getLocalCachedLogoFile(context: Context, key: String): File {
    val dir = File(context.filesDir, "platform_logos").apply { if (!exists()) mkdirs() }
    val file = File(dir, "${key}.png")
    if (!file.exists()) {
        val oldCacheFile = File(File(context.cacheDir, "platform_logos"), "${key}.png")
        if (oldCacheFile.exists()) {
            try { oldCacheFile.copyTo(file, overwrite = true) } catch (e: Exception) { }
        }
    }
    return file
}

private fun ensureLogoCached(context: Context, url: String, key: String) {
    val file = getLocalCachedLogoFile(context, key)
    if (!file.exists() || file.length() == 0L) {
        try {
            val req = Request.Builder().url(url).build()
            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    resp.body?.byteStream()?.use { input ->
                        val bitmap = android.graphics.BitmapFactory.decodeStream(input)
                        if (bitmap != null) {
                            java.io.FileOutputStream(file).use { out ->
                                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, out)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) { }
    }
}

private fun getFastCachedApkIcon(context: Context, file: File): Drawable? {
    if (!file.exists()) return null
    val cacheKey = "${file.name}_${file.lastModified()}"
    fullApkIconMemoryCache.get(cacheKey)?.let { return it }
    apkIconMemoryCache.get(cacheKey)?.let { return it }

    val persistentDir = File(context.filesDir, "apk_icons").apply { if (!exists()) mkdirs() }
    val cacheFile = File(persistentDir, "${cacheKey}.png")
    if (!cacheFile.exists()) {
        val oldCacheFile = File(File(context.cacheDir, "apk_icons"), "${cacheKey}.png")
        if (oldCacheFile.exists()) {
            try { oldCacheFile.copyTo(cacheFile, overwrite = true) } catch (e: Exception) { }
        }
    }
    if (cacheFile.exists()) {
        try {
            val bitmap = android.graphics.BitmapFactory.decodeFile(cacheFile.absolutePath)
            if (bitmap != null) {
                val drawable = android.graphics.drawable.BitmapDrawable(context.resources, bitmap)
                apkIconMemoryCache.put(cacheKey, drawable)
                return drawable
            }
        } catch (e: Exception) { cacheFile.delete() }
    }
    return null
}

private fun getFullApkIcon(context: Context, file: File): Drawable? {
    if (!file.exists()) return null
    val cacheKey = "${file.name}_${file.lastModified()}"
    fullApkIconMemoryCache.get(cacheKey)?.let { return it }

    return try {
        val pm = context.packageManager
        val info = pm.getPackageArchiveInfo(file.absolutePath, 0)
        info?.applicationInfo?.let {
            it.sourceDir = file.absolutePath
            it.publicSourceDir = file.absolutePath
            val rawDrawable = it.loadIcon(pm)
            if (rawDrawable != null) {
                val cacheDir = File(context.filesDir, "apk_icons").apply { if (!exists()) mkdirs() }
                val cacheFile = File(cacheDir, "${cacheKey}.png")
                if (!cacheFile.exists()) {
                    val oldCacheFile = File(File(context.cacheDir, "apk_icons"), "${cacheKey}.png")
                    if (oldCacheFile.exists()) {
                        try { oldCacheFile.copyTo(cacheFile, overwrite = true) } catch (e: Exception) { }
                    }
                }
                if (!cacheFile.exists()) {
                    try {
                        val width = 192
                        val height = 192
                        val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
                        val canvas = android.graphics.Canvas(bitmap)
                        rawDrawable.setBounds(0, 0, width, height)
                        rawDrawable.draw(canvas)

                        java.io.FileOutputStream(cacheFile).use { out ->
                            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 85, out)
                        }
                    } catch (e: Exception) { }
                }

                fullApkIconMemoryCache.put(cacheKey, rawDrawable)
                rawDrawable
            } else null
        }
    } catch (e: Exception) { null }
}

private fun getApkIcon(context: Context, file: File): Drawable? {
    return getFullApkIcon(context, file) ?: getFastCachedApkIcon(context, file)
}

private suspend fun repairApk(context: Context, file: File, platform: String, owner: String, repo: String, version: String, ghToken: String, cbToken: String, languageSetting: String, onProgress: (String) -> Unit): Boolean = withContext(Dispatchers.IO) {
    try {
        val app = OpenSourceApp("", repo, owner, platform, "", "", "")
        val releases = fetchReleasesForApp(app, ghToken, cbToken)
        val release = releases.find { it.version == version } ?: return@withContext false
        val url = release.downloadUrl

        val currentSize = file.length()
        val req = Request.Builder().url(url).addHeader("Range", "bytes=$currentSize-")
        val token = if (platform == "GitHub") ghToken else cbToken
        if (token.isNotBlank()) {
            val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
            req.addHeader("Authorization", authHeader)
        }

        httpClient.newCall(req.build()).execute().use { resp ->
            if (resp.code == 416) return@withContext isApkValid(context, file)
            if (!resp.isSuccessful) return@withContext false
            val body = resp.body ?: return@withContext false
            val len = body.contentLength()
            body.byteStream().use { input ->
                java.io.FileOutputStream(file, true).use { out ->
                    val buf = ByteArray(8 * 1024)
                    var totalRead = 0L
                    var read = input.read(buf)
                    while (read >= 0) {
                        out.write(buf, 0, read)
                        totalRead += read
                        withContext(Dispatchers.Main) {
                            if (len > 0) onProgress("${(totalRead * 100 / len).toInt()}%")
                            else onProgress("${totalRead / 1024 / 1024}${t("mb_loaded", languageSetting)}")
                        }
                        read = input.read(buf)
                    }
                }
            }
        }
        return@withContext isApkValid(context, file)
    } catch (e: Exception) { false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssuesScreen(app: OpenSourceApp, githubToken: String, codebergToken: String, languageSetting: String, onUserClick: (String, String, String) -> Unit, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var issues by remember { mutableStateOf<List<Issue>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var filterOpen by remember { mutableStateOf(true) }
    var selectedIssue by remember { mutableStateOf<Issue?>(null) }
    var showCreateIssue by remember { mutableStateOf(false) }
    var showFilterMenu by remember { mutableStateOf(false) }

    val token = if (app.platform == "GitHub") githubToken else codebergToken

    fun refresh(newIssue: Issue? = null) {
        if (newIssue != null) {
            if (filterOpen) issues = listOf(newIssue) + issues
            return
        }
        isLoading = true
        scope.launch {
            issues = fetchIssues(token, app.owner, app.name, app.platform, if (filterOpen) "open" else "closed")
            isLoading = false
        }
    }

    LaunchedEffect(filterOpen) { refresh() }

    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(t("issues", languageSetting)) },
                    navigationIcon = { IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) } },
                    actions = {
                        Box {
                            TextButton(onClick = { showFilterMenu = true }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (filterOpen) t("open", languageSetting) else t("closed", languageSetting))
                                    Icon(Icons.Default.ArrowDropDown, null)
                                }
                            }
                            DropdownMenu(expanded = showFilterMenu, onDismissRequest = { showFilterMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text(t("open", languageSetting)) },
                                    onClick = { filterOpen = true; showFilterMenu = false },
                                    leadingIcon = { Icon(Icons.Default.RadioButtonChecked, null, tint = Color.Green) }
                                )
                                DropdownMenuItem(
                                    text = { Text(t("closed", languageSetting)) },
                                    onClick = { filterOpen = false; showFilterMenu = false },
                                    leadingIcon = { Icon(Icons.Default.CheckCircle, null, tint = Color.Red) }
                                )
                            }
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { showCreateIssue = true }, containerColor = MaterialTheme.colorScheme.primary) {
                    Icon(Icons.Default.Add, null)
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center), strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                else if (issues.isEmpty()) Text(t("no_issues", languageSetting), Modifier.align(Alignment.Center))
                else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(issues) { issue ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp).clickable { selectedIssue = issue },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(model = issue.userAvatar, contentDescription = null, modifier = Modifier.size(40.dp).clip(CircleShape))
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(issue.title, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("#${issue.number} by ", fontSize = 11.sp, color = Color.Gray)
                                            Text(
                                                text = issue.user,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.clickable { onUserClick(issue.user, app.platform, issue.userAvatar) }
                                            )
                                        }
                                    }
                                    if (issue.comments > 0) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Comment, null, Modifier.size(14.dp), tint = Color.Gray)
                                            Spacer(Modifier.width(4.dp))
                                            Text("${issue.comments}", fontSize = 12.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedIssue != null) {
            IssueDetailScreen(app = app, issue = selectedIssue!!, token = token, languageSetting = languageSetting, onUserClick = { u, p, a -> onUserClick(u, p, a); onDismiss() }, onBack = { selectedIssue = null; refresh() })
        }

        if (showCreateIssue) {
            CreateIssueDialog(app = app, token = token, languageSetting = languageSetting, onDismiss = { newIssue ->
                showCreateIssue = false
                if (newIssue != null) refresh(newIssue) else refresh()
            })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PullRequestsScreen(app: OpenSourceApp, githubToken: String, codebergToken: String, languageSetting: String, onUserClick: (String, String, String) -> Unit, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var prs by remember { mutableStateOf<List<PullRequest>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var filterOpen by remember { mutableStateOf(true) }
    var selectedPR by remember { mutableStateOf<PullRequest?>(null) }
    var showFilterMenu by remember { mutableStateOf(false) }

    val token = if (app.platform == "GitHub") githubToken else codebergToken

    fun refresh() {
        isLoading = true
        scope.launch {
            prs = fetchPullRequests(token, app.owner, app.name, app.platform, if (filterOpen) "open" else "closed")
            isLoading = false
        }
    }

    LaunchedEffect(filterOpen) { refresh() }

    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(t("pull_requests", languageSetting)) },
                    navigationIcon = { IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) } },
                    actions = {
                        Box {
                            TextButton(onClick = { showFilterMenu = true }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (filterOpen) t("open", languageSetting) else t("closed", languageSetting))
                                    Icon(Icons.Default.ArrowDropDown, null)
                                }
                            }
                            DropdownMenu(expanded = showFilterMenu, onDismissRequest = { showFilterMenu = false }) {
                                DropdownMenuItem(text = { Text(t("open", languageSetting)) }, onClick = { filterOpen = true; showFilterMenu = false }, leadingIcon = { Icon(Icons.Default.RadioButtonChecked, null, tint = Color.Green) })
                                DropdownMenuItem(text = { Text(t("closed", languageSetting)) }, onClick = { filterOpen = false; showFilterMenu = false }, leadingIcon = { Icon(Icons.Default.CheckCircle, null, tint = Color.Red) })
                            }
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center), strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                else if (prs.isEmpty()) Text(t("no_pull_requests", languageSetting), Modifier.align(Alignment.Center))
                else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(prs) { pr ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp).clickable { selectedPR = pr },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(model = pr.userAvatar, contentDescription = null, modifier = Modifier.size(40.dp).clip(CircleShape))
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(pr.title, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("#${pr.number} by ", fontSize = 11.sp, color = Color.Gray)
                                            Text(text = pr.user, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onUserClick(pr.user, app.platform, pr.userAvatar) })
                                        }
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedPR != null) {
            PRDetailScreen(app = app, pr = selectedPR!!, token = token, languageSetting = languageSetting, onUserClick = { u, p, a -> onUserClick(u, p, a); onDismiss() }, onBack = { selectedPR = null; refresh() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PRDetailScreen(app: OpenSourceApp, pr: PullRequest, token: String, languageSetting: String, onUserClick: (String, String, String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    var comments by remember { mutableStateOf<List<IssueComment>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var commentText by remember { mutableStateOf("") }
    val myProfile = remember { mutableStateOf<UserProfile?>(null) }
    var showMergeConfirm by remember { mutableStateOf(false) }

    var uploadingImage by remember { mutableStateOf(false) }
    var commentToDelete by remember { mutableStateOf<IssueComment?>(null) }

    val showCommentBar by remember {
        derivedStateOf {
            commentText.isNotBlank() || listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 120 || listState.layoutInfo.visibleItemsInfo.any { it.index > 0 }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            uploadingImage = true
            scope.launch {
                val url = uploadImageFile(context, uri, token, app, languageSetting)
                if (url != null) {
                    commentText += (if (commentText.isBlank()) "" else "\n") + "![]($url)\n"
                } else {
                    Toast.makeText(context, t("status_error", languageSetting), Toast.LENGTH_SHORT).show()
                }
                uploadingImage = false
            }
        }
    }

    LaunchedEffect(Unit) {
        myProfile.value = if (app.platform == "GitHub") fetchGitHubProfile(token) else fetchCodebergProfile(token)
        comments = fetchIssueComments(token, app.owner, app.name, app.platform, pr.number, myProfile.value?.login)
        isLoading = false
    }

    if (showMergeConfirm) {
        AlertDialog(
            onDismissRequest = { showMergeConfirm = false },
            title = { Text(t("merge", languageSetting)) },
            text = { Text(t("merge_confirm", languageSetting)) },
            confirmButton = { Button(onClick = { scope.launch { if (mergePullRequest(token, app.owner, app.name, app.platform, pr.number)) onBack(); showMergeConfirm = false } }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) { Text(t("yes_merge", languageSetting)) } },
            dismissButton = { TextButton(onClick = { showMergeConfirm = false }) { Text(t("cancel", languageSetting)) } }
        )
    }

    if (commentToDelete != null) {
        AlertDialog(
            onDismissRequest = { commentToDelete = null },
            title = { Text(t("delete_comment_title", languageSetting)) },
            text = { Text(t("delete_comment_confirm", languageSetting)) },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        if (deleteComment(token, app.owner, app.name, app.platform, commentToDelete!!.id)) {
                            comments = fetchIssueComments(token, app.owner, app.name, app.platform, pr.number, myProfile.value?.login)
                        }
                        commentToDelete = null
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text(t("yes_delete", languageSetting)) }
            },
            dismissButton = { TextButton(onClick = { commentToDelete = null }) { Text(t("cancel", languageSetting)) } }
        )
    }

    Dialog(onDismissRequest = onBack, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("#${pr.number}") },
                        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                        actions = {
                            if (pr.state == "open" && app.owner == myProfile.value?.login) {
                                Button(onClick = { showMergeConfirm = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)), modifier = Modifier.padding(end = 8.dp)) {
                                    Text(t("merge", languageSetting))
                                }
                            }
                        }
                    )
                }
            ) { padding ->
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 80.dp)) {
                item(key = "pr_body") {
                    Card(modifier = Modifier.fillMaxWidth().padding(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(model = pr.userAvatar, contentDescription = null, modifier = Modifier.size(36.dp).clip(CircleShape).clickable { onUserClick(pr.user, app.platform, pr.userAvatar) })
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = pr.user, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.clickable { onUserClick(pr.user, app.platform, pr.userAvatar) })
                                    val statusColor = when(pr.state) {
                                        "open" -> Color(0xFF4CAF50)
                                        "merged" -> Color(0xFF673AB7)
                                        else -> Color(0xFFE57373)
                                    }
                                    Text(t(pr.state, languageSetting), color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp)); Text(pr.title, fontSize = 19.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(8.dp))
                            MarkdownBody(pr.body, languageSetting = languageSetting)
                        }
                    }
                }
                item(key = "comments_header") {
                    Text(t("comments", languageSetting), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 16.sp)
                }
                if (isLoading) item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                items(comments) { comment ->
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                        Row(Modifier.padding(8.dp)) {
                            AsyncImage(model = comment.userAvatar, contentDescription = null, modifier = Modifier.size(32.dp).clip(CircleShape).clickable { onUserClick(comment.user, app.platform, comment.userAvatar) })
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = comment.user, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f).clickable { onUserClick(comment.user, app.platform, comment.userAvatar) })
                                    if (comment.user == myProfile.value?.login) {
                                        IconButton(onClick = { commentToDelete = comment }, modifier = Modifier.size(20.dp)) { Icon(Icons.Default.Delete, null, tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(16.dp)) }
                                    }
                                }
                                MarkdownBody(comment.body, languageSetting = languageSetting)
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                    val isLiked = comment.myReactionId != null
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { scope.launch { if (toggleReaction(token, app.owner, app.name, app.platform, comment.id, comment.myReactionId)) comments = fetchIssueComments(token, app.owner, app.name, app.platform, pr.number, myProfile.value?.login) } }
                                            .padding(6.dp)
                                    ) {
                                        Icon(
                                            if (isLiked) Icons.Default.ThumbUp else Icons.Default.ThumbUpOffAlt,
                                            null,
                                            Modifier.size(18.dp),
                                            tint = if (isLiked) MaterialTheme.colorScheme.primary else Color.Gray
                                        )
                                        if (comment.reactions > 0) {
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "${comment.reactions}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isLiked) MaterialTheme.colorScheme.primary else Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.Gray.copy(alpha = 0.1f))
                }
            }

            AnimatedVisibility(
                visible = showCommentBar,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(300)),
                exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(300))
            ) {
                Surface(tonalElevation = 8.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    Column(Modifier.padding(8.dp)) {
                        if (uploadingImage) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                        }
                        val imageLinks = "!\\[.*?]\\((.*?)\\)".toRegex().findAll(commentText).map { it.groupValues[1] }.toList()
                        if (imageLinks.isNotEmpty()) {
                            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                                items(imageLinks) { url ->
                                    AsyncImage(model = url, contentDescription = null, modifier = Modifier.size(60.dp).clip(RoundedCornerShape(4.dp)), contentScale = ContentScale.Crop)
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { photoPicker.launch("image/*") }) { Icon(Icons.Default.AddPhotoAlternate, null, tint = MaterialTheme.colorScheme.primary) }
                            OutlinedTextField(value = commentText, onValueChange = { commentText = it }, placeholder = { Text(t("write_comment", languageSetting)) }, modifier = Modifier.weight(1f), maxLines = 5)
                            IconButton(onClick = { scope.launch { if (commentText.isNotBlank() && postComment(token, app.owner, app.name, app.platform, pr.number, commentText)) { commentText = ""; comments = fetchIssueComments(token, app.owner, app.name, app.platform, pr.number, myProfile.value?.login) } } }, enabled = commentText.isNotBlank()) { Icon(Icons.Default.Send, null, tint = if(commentText.isNotBlank()) MaterialTheme.colorScheme.primary else Color.Gray) }
                        }
                    }
                }
            }
        }
    }
}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepoStatsScreen(app: OpenSourceApp, githubToken: String, codebergToken: String, languageSetting: String, onDismiss: () -> Unit) {
    var stats by remember { mutableStateOf<RepoStats?>(null) }
    var releases by remember { mutableStateOf<List<AppRelease>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val token = if (app.platform == "GitHub") githubToken else codebergToken

    LaunchedEffect(Unit) {
        val s = fetchRepoStats(app, token)
        val r = fetchReleasesForApp(app, githubToken, codebergToken)
        stats = s
        releases = r
        isLoading = false
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(t("repo_stats", languageSetting)) },
                    navigationIcon = { IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) } }
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center), strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                else {
                    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
                        if (stats != null) {
                            item {
                                Spacer(Modifier.height(16.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    StatsCard(t("stars", languageSetting), stats!!.stars.toString(), Icons.Default.Star, Color(0xFFFFD700), Modifier.weight(1f))
                                    StatsCard(t("forks", languageSetting), stats!!.forks.toString(), Icons.Default.AccountTree, Color(0xFF607D8B), Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(12.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    StatsCard(t("watchers", languageSetting), stats!!.watchers.toString(), Icons.Default.Visibility, Color(0xFF2196F3), Modifier.weight(1f))
                                    StatsCard(t("language", languageSetting), stats!!.language, Icons.Default.Code, Color(0xFF4CAF50), Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(32.dp))
                            }
                        }

                        if (releases.isNotEmpty()) {
                            val totalDownloads = releases.sumOf { it.downloadCount }
                            item {
                                Text(t("total_downloads", languageSetting), fontWeight = FontWeight.Black, fontSize = 22.sp)
                                Text("$totalDownloads", fontSize = 42.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(24.dp))
                                Text(t("downloads_per_version", languageSetting), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(Modifier.height(12.dp))
                            }
                            items(releases) { release ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(release.version, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                                if (release.assetName.isNotBlank()) {
                                                    Spacer(Modifier.width(10.dp))
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            text = release.assetName,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(if (release.isPreRelease) t("pre_release", languageSetting) else t("stable_release", languageSetting), fontSize = 12.sp, color = Color.Gray)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape).padding(horizontal = 12.dp, vertical = 6.dp)) {
                                            Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(6.dp))
                                            Text("${release.downloadCount}", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(32.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(12.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        }
    }
}


private sealed interface MarkdownSegment {
    data class Text(val content: String) : MarkdownSegment
    data class Image(val url: String) : MarkdownSegment
}

private fun parseMarkdownSegments(rawText: String): List<MarkdownSegment> {
    val cleanText = rawText.replace("\uFFFC", "")
    val imagePattern = "(?:!\\[.*?\\]\\((.*?)\\))|(?:<img[^>]+src=[\"']([^\"']+)[\"'][^>]*>)".toRegex(RegexOption.IGNORE_CASE)
    val segments = mutableListOf<MarkdownSegment>()
    var lastIndex = 0

    for (match in imagePattern.findAll(cleanText)) {
        val textBefore = cleanText.substring(lastIndex, match.range.first)
        if (textBefore.isNotEmpty()) {
            segments.add(MarkdownSegment.Text(textBefore))
        }
        val url = match.groupValues[1].ifEmpty { match.groupValues[2] }.trim()
        if (url.isNotBlank()) {
            segments.add(MarkdownSegment.Image(url))
        }
        lastIndex = match.range.last + 1
    }

    if (lastIndex < cleanText.length) {
        val remainingText = cleanText.substring(lastIndex)
        if (remainingText.isNotEmpty()) {
            segments.add(MarkdownSegment.Text(remainingText))
        }
    }

    return segments
}

@Composable
fun MarkdownBody(text: String, languageSetting: String, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val segments = remember(text) { parseMarkdownSegments(text) }

    Column(modifier = modifier) {
        segments.forEach { segment ->
            when (segment) {
                is MarkdownSegment.Text -> {
                    MarkdownText(
                        markdown = segment.content,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        linkColor = MaterialTheme.colorScheme.primary,
                        onLinkClicked = { url ->
                            try { uriHandler.openUri(url) } catch (e: Exception) {}
                        }
                    )
                }
                is MarkdownSegment.Image -> {
                    AsyncImage(
                        model = segment.url,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.FillWidth
                    )
                }
            }
        }
    }
}

private suspend fun uploadImageFile(
    context: Context,
    uri: android.net.Uri,
    token: String,
    app: OpenSourceApp,
    languageSetting: String
): String? = withContext(Dispatchers.IO) {
    try {
        val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: return@withContext null
        val fileName = getFileName(context, uri)
        val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

        if (token.isBlank()) return@withContext null

        if (uploadFileToPlatform(token, app.owner, app.name, ".opi_store/uploads/$fileName", base64, app.platform, languageSetting)) {
            return@withContext if (app.platform == "GitHub")
                "https://raw.githubusercontent.com/${app.owner}/${app.name}/HEAD/.opi_store/uploads/$fileName"
            else
                "https://codeberg.org/${app.owner}/${app.name}/raw/branch/main/.opi_store/uploads/$fileName"
        }

        val profile = if (app.platform == "GitHub") fetchGitHubProfile(token) else fetchCodebergProfile(token)
        val myLogin = profile?.login ?: return@withContext null

        if (uploadFileToPlatform(token, myLogin, myLogin, ".opi_store/uploads/$fileName", base64, app.platform, languageSetting)) {
            return@withContext if (app.platform == "GitHub")
                "https://raw.githubusercontent.com/$myLogin/$myLogin/HEAD/.opi_store/uploads/$fileName"
            else
                "https://codeberg.org/$myLogin/$myLogin/raw/branch/main/.opi_store/uploads/$fileName"
        }

        val created = if (app.platform == "GitHub") {
            createGitHubRepo(token, myLogin, "Opi Store uploads", false)
        } else {
            false
        }

        if (created && uploadFileToPlatform(token, myLogin, myLogin, ".opi_store/uploads/$fileName", base64, app.platform, languageSetting)) {
            return@withContext if (app.platform == "GitHub")
                "https://raw.githubusercontent.com/$myLogin/$myLogin/HEAD/.opi_store/uploads/$fileName"
            else
                "https://codeberg.org/$myLogin/$myLogin/raw/branch/main/.opi_store/uploads/$fileName"
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return@withContext null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueDetailScreen(app: OpenSourceApp, issue: Issue, token: String, languageSetting: String, onUserClick: (String, String, String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    var comments by remember { mutableStateOf<List<IssueComment>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var commentText by remember { mutableStateOf("") }
    val myProfile = remember { mutableStateOf<UserProfile?>(null) }

    var uploadingImage by remember { mutableStateOf(false) }

    var showDeleteIssueConfirm by remember { mutableStateOf(false) }
    var commentToDelete by remember { mutableStateOf<IssueComment?>(null) }

    val showCommentBar by remember {
        derivedStateOf {
            commentText.isNotBlank() || listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 120 || listState.layoutInfo.visibleItemsInfo.any { it.index > 0 }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            uploadingImage = true
            scope.launch {
                val url = uploadImageFile(context, uri, token, app, languageSetting)
                if (url != null) {
                    commentText += (if (commentText.isBlank()) "" else "\n") + "![]($url)\n"
                } else {
                    Toast.makeText(context, t("status_error", languageSetting), Toast.LENGTH_SHORT).show()
                }
                uploadingImage = false
            }
        }
    }

    LaunchedEffect(Unit) {
        myProfile.value = if (app.platform == "GitHub") fetchGitHubProfile(token) else fetchCodebergProfile(token)
        comments = fetchIssueComments(token, app.owner, app.name, app.platform, issue.number, myProfile.value?.login)
        isLoading = false
    }

    if (showDeleteIssueConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteIssueConfirm = false },
            title = { Text(t("delete_issue_title", languageSetting)) },
            text = { Text(t("delete_issue_confirm", languageSetting)) },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        if (deleteIssue(token, app.owner, app.name, app.platform, issue)) onBack()
                        showDeleteIssueConfirm = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text(t("yes_delete", languageSetting)) }
            },
            dismissButton = { TextButton(onClick = { showDeleteIssueConfirm = false }) { Text(t("cancel", languageSetting)) } }
        )
    }

    if (commentToDelete != null) {
        AlertDialog(
            onDismissRequest = { commentToDelete = null },
            title = { Text(t("delete_comment_title", languageSetting)) },
            text = { Text(t("delete_comment_confirm", languageSetting)) },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        if (deleteComment(token, app.owner, app.name, app.platform, commentToDelete!!.id)) {
                            comments = fetchIssueComments(token, app.owner, app.name, app.platform, issue.number, myProfile.value?.login)
                        }
                        commentToDelete = null
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text(t("yes_delete", languageSetting)) }
            },
            dismissButton = { TextButton(onClick = { commentToDelete = null }) { Text(t("cancel", languageSetting)) } }
        )
    }

    Dialog(onDismissRequest = onBack, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("#${issue.number}") },
                        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                        actions = {
                            if (issue.user == myProfile.value?.login) {
                                IconButton(onClick = { showDeleteIssueConfirm = true }) { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                            }
                        }
                    )
                }
            ) { padding ->
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 80.dp)) {
                item(key = "issue_body") {
                    Card(modifier = Modifier.fillMaxWidth().padding(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = issue.userAvatar,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp).clip(CircleShape).clickable { onUserClick(issue.user, app.platform, issue.userAvatar) }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = issue.user,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.clickable { onUserClick(issue.user, app.platform, issue.userAvatar) }
                                    )
                                    Text(if (issue.state == "open") t("open", languageSetting) else t("closed", languageSetting), color = if (issue.state == "open") Color(0xFF4CAF50) else Color(0xFFE57373), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp)); Text(issue.title, fontSize = 19.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(8.dp))
                            MarkdownBody(issue.body, languageSetting = languageSetting)
                        }
                    }
                }
                item(key = "comments_header") {
                    Text(t("comments", languageSetting), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 16.sp)
                }
                if (isLoading) item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                items(comments) { comment ->
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                        Row(Modifier.padding(8.dp)) {
                            AsyncImage(
                                model = comment.userAvatar,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp).clip(CircleShape).clickable { onUserClick(comment.user, app.platform, comment.userAvatar) }
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = comment.user,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f).clickable { onUserClick(comment.user, app.platform, comment.userAvatar) }
                                    )
                                    if (comment.user == myProfile.value?.login) {
                                        IconButton(onClick = { commentToDelete = comment }, modifier = Modifier.size(20.dp)) { Icon(Icons.Default.Delete, null, tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(16.dp)) }
                                    }
                                }
                                MarkdownBody(comment.body, languageSetting = languageSetting)
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                    val isLiked = comment.myReactionId != null
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { scope.launch { if (toggleReaction(token, app.owner, app.name, app.platform, comment.id, comment.myReactionId)) comments = fetchIssueComments(token, app.owner, app.name, app.platform, issue.number, myProfile.value?.login) } }
                                            .padding(6.dp)
                                    ) {
                                        Icon(
                                            if (isLiked) Icons.Default.ThumbUp else Icons.Default.ThumbUpOffAlt,
                                            null,
                                            Modifier.size(18.dp),
                                            tint = if (isLiked) MaterialTheme.colorScheme.primary else Color.Gray
                                        )
                                        if (comment.reactions > 0) {
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "${comment.reactions}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isLiked) MaterialTheme.colorScheme.primary else Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.Gray.copy(alpha = 0.1f))
                }
            }

            AnimatedVisibility(
                visible = showCommentBar,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(300)),
                exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(300))
            ) {
                Surface(tonalElevation = 8.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    Column(Modifier.padding(8.dp)) {
                        if (uploadingImage) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                        }
                        val imageLinks = "!\\[.*?]\\((.*?)\\)".toRegex().findAll(commentText).map { it.groupValues[1] }.toList()
                        if (imageLinks.isNotEmpty()) {
                            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                                items(imageLinks) { url ->
                                    AsyncImage(model = url, contentDescription = null, modifier = Modifier.size(60.dp).clip(RoundedCornerShape(4.dp)), contentScale = ContentScale.Crop)
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { photoPicker.launch("image/*") }) { Icon(Icons.Default.AddPhotoAlternate, null, tint = MaterialTheme.colorScheme.primary) }
                            OutlinedTextField(value = commentText, onValueChange = { commentText = it }, placeholder = { Text(t("write_comment", languageSetting)) }, modifier = Modifier.weight(1f), maxLines = 5)
                            IconButton(onClick = { scope.launch { if (commentText.isNotBlank() && postComment(token, app.owner, app.name, app.platform, issue.number, commentText)) { commentText = ""; comments = fetchIssueComments(token, app.owner, app.name, app.platform, issue.number, myProfile.value?.login) } } }, enabled = commentText.isNotBlank() && !uploadingImage) { Icon(Icons.Default.Send, null, tint = if(commentText.isNotBlank() && !uploadingImage) MaterialTheme.colorScheme.primary else Color.Gray) }
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
fun CreateIssueDialog(app: OpenSourceApp, token: String, languageSetting: String, onDismiss: (Issue?) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var uploadingImage by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            uploadingImage = true
            scope.launch {
                val url = uploadImageFile(context, uri, token, app, languageSetting)
                if (url != null) {
                    body += (if (body.isBlank()) "" else "\n") + "![]($url)\n"
                } else {
                    Toast.makeText(context, t("status_error", languageSetting), Toast.LENGTH_SHORT).show()
                }
                uploadingImage = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = { onDismiss(null) },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
        title = { Text(t("new_issue", languageSetting)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(t("title", languageSetting)) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text(t("body", languageSetting)) }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                Spacer(Modifier.height(12.dp))

                if (uploadingImage) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                }
                val imageLinks = "!\\[.*?]\\((.*?)\\)".toRegex().findAll(body).map { it.groupValues[1] }.toList()
                if (imageLinks.isNotEmpty()) {
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                        items(imageLinks) { url ->
                            AsyncImage(model = url, contentDescription = null, modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                        }
                    }
                }

                Button(
                    onClick = { photoPicker.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(t("upload_image", languageSetting), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = { Button(onClick = { scope.launch { val newIssue = createIssue(token, app.owner, app.name, app.platform, title, body); if (newIssue != null) onDismiss(newIssue) } }, enabled = title.isNotBlank() && !uploadingImage) { Text(t("post", languageSetting)) } },
        dismissButton = { TextButton(onClick = { onDismiss(null) }) { Text(t("cancel", languageSetting)) } }
    )
}

private suspend fun fetchIssues(token: String, owner: String, repo: String, platform: String, state: String): List<Issue> = withContext(Dispatchers.IO) {
    val list = mutableListOf<Issue>()
    try {
        val auth = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/issues?state=$state" else "https://codeberg.org/api/v1/repos/$owner/$repo/issues?state=$state"
        httpClient.newCall(Request.Builder().url(url).addHeader("Authorization", auth).build()).execute().use { resp ->
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i); if (obj.has("pull_request")) continue
                val user = obj.getJSONObject("user")
                list.add(Issue(obj.getString("id"), obj.getInt("number"), obj.getString("title"), obj.optString("body", ""), obj.getString("state"), user.getString("login"), user.getString("avatar_url"), obj.optInt("comments", 0), obj.optString("node_id")))
            }
        }
    } catch (e: Exception) {}
    list
}

private suspend fun fetchPullRequests(token: String, owner: String, repo: String, platform: String, state: String): List<PullRequest> = withContext(Dispatchers.IO) {
    val list = mutableListOf<PullRequest>()
    try {
        val auth = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/pulls?state=$state" else "https://codeberg.org/api/v1/repos/$owner/$repo/pulls?state=$state"
        httpClient.newCall(Request.Builder().url(url).addHeader("Authorization", auth).addHeader("User-Agent", "OpiStore").build()).execute().use { resp ->
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val user = obj.getJSONObject("user")
                val state = obj.getString("state")
                val isMerged = if (platform == "GitHub") !obj.isNull("merged_at") else obj.optBoolean("merged", false)
                val displayState = if (isMerged) "merged" else state
                list.add(PullRequest(
                    obj.getString("id"),
                    obj.getInt("number"),
                    obj.getString("title"),
                    obj.optString("body", ""),
                    displayState,
                    user.getString("login"),
                    user.getString("avatar_url"),
                    0,
                    obj.optString("created_at", ""),
                    obj.optJSONObject("head")?.optString("label", "")
                ))
            }
        }
    } catch (e: Exception) {}
    list
}

private suspend fun mergePullRequest(token: String, owner: String, repo: String, platform: String, number: Int): Boolean = withContext(Dispatchers.IO) {
    try {
        val auth = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/pulls/$number/merge" else "https://codeberg.org/api/v1/repos/$owner/$repo/pulls/$number/merge"
        val body = JSONObject().toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url(url).put(body).addHeader("Authorization", auth).addHeader("User-Agent", "OpiStore").build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun fetchIssueComments(token: String, owner: String, repo: String, platform: String, number: Int, myLogin: String?): List<IssueComment> = withContext(Dispatchers.IO) {
    val list = mutableListOf<IssueComment>()
    try {
        val auth = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/issues/comments" else "https://codeberg.org/api/v1/repos/$owner/$repo/issues/$number/comments"
        val targetUrl = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/issues/$number/comments" else url

        httpClient.newCall(Request.Builder().url(targetUrl).addHeader("Authorization", auth).build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext list
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i); val user = obj.getJSONObject("user")

                var reactions = 0
                var myReactionId: String? = null

                if (platform == "GitHub") {
                    reactions = if (obj.has("reactions")) obj.getJSONObject("reactions").optInt("total_count", 0) else 0
                    if (myLogin != null) {
                        val reactionUrl = "https://api.github.com/repos/$owner/$repo/issues/comments/${obj.getString("id")}/reactions"
                        httpClient.newCall(Request.Builder().url(reactionUrl).addHeader("Authorization", auth).build()).execute().use { rResp ->
                            if (rResp.isSuccessful) {
                                val rArr = JSONArray(rResp.body?.string() ?: "[]")
                                for (j in 0 until rArr.length()) {
                                    val rObj = rArr.getJSONObject(j)
                                    if (rObj.getJSONObject("user").getString("login") == myLogin && rObj.getString("content") == "+1") {
                                        myReactionId = rObj.getString("id")
                                        break
                                    }
                                }
                            }
                        }
                    }
                } else if (platform == "Codeberg") {
                    if (obj.has("reactions")) {
                        val rArr = obj.optJSONArray("reactions")
                        if (rArr != null) {
                            reactions = rArr.length()
                            if (myLogin != null) {
                                for (j in 0 until rArr.length()) {
                                    val rObj = rArr.getJSONObject(j)
                                    if (rObj.optJSONObject("user")?.optString("login") == myLogin && rObj.optString("content") == "+1") {
                                        myReactionId = "exists"
                                        break
                                    }
                                }
                            }
                        }
                    }
                }

                list.add(IssueComment(obj.getString("id"), obj.getString("body"), user.getString("login"), user.getString("avatar_url"), reactions, myReactionId))
            }
        }
    } catch (e: Exception) {}
    list
}

private suspend fun postComment(token: String, owner: String, repo: String, platform: String, number: Int, body: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val auth = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/issues/$number/comments" else "https://codeberg.org/api/v1/repos/$owner/$repo/issues/$number/comments"
        val json = JSONObject().apply { put("body", body) }.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url(url).post(json).addHeader("Authorization", auth).build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun createIssue(token: String, owner: String, repo: String, platform: String, title: String, body: String): Issue? = withContext(Dispatchers.IO) {
    try {
        val auth = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/issues" else "https://codeberg.org/api/v1/repos/$owner/$repo/issues"
        val json = JSONObject().apply { put("title", title); put("body", body) }.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url(url).post(json).addHeader("Authorization", auth).addHeader("User-Agent", "OpiStore").build()).execute().use { resp ->
            val bodyStr = resp.body?.string() ?: ""
            if (resp.isSuccessful && bodyStr.isNotBlank()) {
                val obj = JSONObject(bodyStr)
                val user = obj.getJSONObject("user")
                Issue(obj.getString("id"), obj.getInt("number"), obj.getString("title"), obj.optString("body", ""), obj.getString("state"), user.getString("login"), user.getString("avatar_url"), 0, obj.optString("node_id"))
            } else null
        }
    } catch (e: Exception) { null }
}

private suspend fun deleteIssue(token: String, owner: String, repo: String, platform: String, issue: Issue): Boolean = withContext(Dispatchers.IO) {
    try {
        if (platform == "GitHub" && issue.nodeId != null) {
            val query = "mutation { deleteIssue(input: {issueId: \"${issue.nodeId}\"}) { clientMutationId } }"
            val json = JSONObject().apply { put("query", query) }.toString().toRequestBody("application/json".toMediaType())
            httpClient.newCall(Request.Builder().url("https://api.github.com/graphql").post(json).addHeader("Authorization", "Bearer $token").addHeader("User-Agent", "OpiStore").build()).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext false
                val body = resp.body?.string() ?: ""
                !body.contains("\"errors\":")
            }
        } else {
            val auth = if (platform == "GitHub") "Bearer $token" else "token $token"
            val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/issues/${issue.number}" else "https://codeberg.org/api/v1/repos/$owner/$repo/issues/${issue.number}"
            httpClient.newCall(Request.Builder().url(url).delete().addHeader("Authorization", auth).addHeader("User-Agent", "OpiStore").build()).execute().use { it.isSuccessful }
        }
    } catch (e: Exception) { false }
}

private suspend fun deleteComment(token: String, owner: String, repo: String, platform: String, id: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val auth = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/issues/comments/$id" else "https://codeberg.org/api/v1/repos/$owner/$repo/issues/comments/$id"
        httpClient.newCall(Request.Builder().url(url).delete().addHeader("Authorization", auth).build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun toggleReaction(token: String, owner: String, repo: String, platform: String, commentId: String, currentReactionId: String?): Boolean = withContext(Dispatchers.IO) {
    try {
        if (platform == "GitHub") {
            if (currentReactionId != null) {
                val url = "https://api.github.com/repos/$owner/$repo/issues/comments/$commentId/reactions/$currentReactionId"
                httpClient.newCall(Request.Builder().url(url).delete().addHeader("Authorization", "Bearer $token").build()).execute().use { it.isSuccessful }
            } else {
                val url = "https://api.github.com/repos/$owner/$repo/issues/comments/$commentId/reactions"
                val json = JSONObject().apply { put("content", "+1") }.toString().toRequestBody("application/json".toMediaType())
                httpClient.newCall(Request.Builder().url(url).post(json).addHeader("Authorization", "Bearer $token").addHeader("Accept", "application/vnd.github.squirrel-girl-preview+json").build()).execute().use { it.isSuccessful }
            }
        } else if (platform == "Codeberg") {
            val url = "https://codeberg.org/api/v1/repos/$owner/$repo/issues/comments/$commentId/reactions"
            val jsonBody = JSONObject().apply { put("content", "+1") }.toString().toRequestBody("application/json".toMediaType())
            val req = if (currentReactionId != null) {
                Request.Builder().url(url).delete(jsonBody).addHeader("Authorization", "token $token").build()
            } else {
                Request.Builder().url(url).post(jsonBody).addHeader("Authorization", "token $token").build()
            }
            httpClient.newCall(req).execute().use { it.isSuccessful }
        } else false
    } catch (e: Exception) { false }
}

private suspend fun fetchBranches(token: String, owner: String, repo: String, platform: String): List<String> = withContext(Dispatchers.IO) {
    val list = mutableListOf<String>()
    try {
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/branches" else "https://codeberg.org/api/v1/repos/$owner/$repo/branches"
        httpClient.newCall(Request.Builder().url(url).addHeader("Authorization", authHeader).build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext emptyList()
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) { list.add(arr.getJSONObject(i).getString("name")) }
        }
    } catch (e: Exception) {}
    list
}

private suspend fun fetchTags(token: String, owner: String, repo: String, platform: String): List<String> = withContext(Dispatchers.IO) {
    val list = mutableListOf<String>()
    try {
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/tags" else "https://codeberg.org/api/v1/repos/$owner/$repo/tags"
        httpClient.newCall(Request.Builder().url(url).addHeader("Authorization", authHeader).build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext emptyList()
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) { list.add(arr.getJSONObject(i).getString("name")) }
        }
    } catch (e: Exception) {}
    list
}

private suspend fun fetchFilesFromPlatform(token: String, owner: String, repo: String, platform: String, path: String = "", branch: String? = null): List<ProjectFile> = withContext(Dispatchers.IO) {
    val list = mutableListOf<ProjectFile>()
    try {
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        val baseUrl = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/contents" else "https://codeberg.org/api/v1/repos/$owner/$repo/contents"
        var url = if (path.isEmpty()) baseUrl else "$baseUrl/$path"
        if (branch != null) url += "?ref=$branch"

        httpClient.newCall(Request.Builder().url(url).addHeader("Authorization", authHeader).build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext emptyList()
            val arr = JSONArray(resp.body?.string() ?: "[]")
            for (i in 0 until arr.length()) { val obj = arr.getJSONObject(i); list.add(ProjectFile(obj.getString("name"), obj.getString("path"), obj.getString("type"), obj.getString("sha"), obj.optString("download_url", ""))) }
        }
    } catch (e: Exception) {}
    list.sortedBy { it.type == "file" }
}

private suspend fun fetchFileContent(token: String, owner: String, repo: String, path: String, platform: String, branch: String? = null): String? = withContext(Dispatchers.IO) {
    try {
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        var url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/contents/$path" else "https://codeberg.org/api/v1/repos/$owner/$repo/contents/$path"
        if (branch != null) url += "?ref=$branch"
        httpClient.newCall(Request.Builder().url(url).addHeader("Authorization", authHeader).build()).execute().use { resp ->
            val json = JSONObject(resp.body?.string() ?: "")
            String(Base64.decode(json.getString("content").replace("\n", ""), Base64.DEFAULT))
        }
    } catch (e: Exception) { null }
}

private suspend fun updateFileOnPlatform(token: String, owner: String, repo: String, path: String, content: String, sha: String, platform: String, languageSetting: String, branch: String? = null): Boolean = withContext(Dispatchers.IO) {
    try {
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/contents/$path" else "https://codeberg.org/api/v1/repos/$owner/$repo/contents/$path"
        val bodyObj = JSONObject().apply {
            put("message", t("edit_via_app", languageSetting))
            put("content", Base64.encodeToString(content.toByteArray(), Base64.NO_WRAP))
            put("sha", sha)
            if (branch != null) put("branch", branch)
        }
        val body = bodyObj.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url(url).put(body).addHeader("Authorization", authHeader).build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun uploadFileToPlatform(token: String, owner: String, repo: String, path: String, content: String, platform: String, languageSetting: String, branch: String? = null): Boolean = withContext(Dispatchers.IO) {
    try {
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/contents/$path" else "https://codeberg.org/api/v1/repos/$owner/$repo/contents/$path"
        val bodyObj = JSONObject().apply {
            put("message", t("upload_via_app", languageSetting))
            put("content", content)
            if (branch != null) put("branch", branch)
        }
        val body = bodyObj.toString().toRequestBody("application/json".toMediaType())
        val reqBuilder = Request.Builder().url(url).addHeader("Authorization", authHeader)
        if (platform == "GitHub") {
            reqBuilder.put(body)
        } else {
            reqBuilder.post(body)
        }
        val resp = httpClient.newCall(reqBuilder.build()).execute()
        if (!resp.isSuccessful && platform != "GitHub") {
            resp.close()
            httpClient.newCall(Request.Builder().url(url).put(body).addHeader("Authorization", authHeader).build()).execute().use { it.isSuccessful }
        } else {
            resp.isSuccessful.also { resp.close() }
        }
    } catch (e: Exception) { false }
}

private suspend fun deleteFileFromPlatform(token: String, owner: String, repo: String, platform: String, path: String, sha: String, branch: String?, languageSetting: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val authHeader = if (platform == "GitHub") "Bearer $token" else "token $token"
        val url = if (platform == "GitHub") "https://api.github.com/repos/$owner/$repo/contents/$path" else "https://codeberg.org/api/v1/repos/$owner/$repo/contents/$path"
        var actualSha = sha
        if (actualSha.isBlank()) {
            var fetchUrl = url
            if (branch != null) fetchUrl += "?ref=$branch"
            val resp = httpClient.newCall(Request.Builder().url(fetchUrl).addHeader("Authorization", authHeader).build()).execute()
            if (resp.isSuccessful) {
                val json = JSONObject(resp.body?.string() ?: "")
                actualSha = json.optString("sha", "")
            }
        }
        val bodyObj = JSONObject().apply {
            put("message", if (languageSetting == "de") "Datei löschen via App" else "Delete file via app")
            put("sha", actualSha)
            if (branch != null) put("branch", branch)
        }
        val req = Request.Builder().url(url).delete(bodyObj.toString().toRequestBody("application/json".toMediaType())).addHeader("Authorization", authHeader).build()
        httpClient.newCall(req).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun deleteFolderFromPlatform(token: String, owner: String, repo: String, platform: String, path: String, branch: String?, languageSetting: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val items = fetchFilesFromPlatform(token, owner, repo, platform, path, branch)
        var allSuccess = true
        for (item in items) {
            if (item.type == "dir") {
                val subSuccess = deleteFolderFromPlatform(token, owner, repo, platform, item.path, branch, languageSetting)
                if (!subSuccess) allSuccess = false
            } else {
                val fileSuccess = deleteFileFromPlatform(token, owner, repo, platform, item.path, item.sha, branch, languageSetting)
                if (!fileSuccess) allSuccess = false
            }
        }
        allSuccess
    } catch (e: Exception) { false }
}

private suspend fun renameFileFromPlatform(token: String, owner: String, repo: String, platform: String, oldPath: String, sha: String, newPath: String, branch: String?, languageSetting: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val content = fetchFileContent(token, owner, repo, oldPath, platform, branch) ?: return@withContext false
        val base64Content = Base64.encodeToString(content.toByteArray(), Base64.NO_WRAP)
        val uploaded = uploadFileToPlatform(token, owner, repo, newPath, base64Content, platform, languageSetting, branch)
        if (!uploaded) return@withContext false
        deleteFileFromPlatform(token, owner, repo, platform, oldPath, sha, branch, languageSetting)
    } catch (e: Exception) { false }
}

private suspend fun renameFolderFromPlatform(token: String, owner: String, repo: String, platform: String, oldFolderPath: String, newFolderPath: String, branch: String?, languageSetting: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val items = fetchFilesFromPlatform(token, owner, repo, platform, oldFolderPath, branch)
        var allSuccess = true
        for (item in items) {
            val subName = item.path.substringAfter("$oldFolderPath/")
            val targetPath = "$newFolderPath/$subName"
            if (item.type == "dir") {
                val subSuccess = renameFolderFromPlatform(token, owner, repo, platform, item.path, targetPath, branch, languageSetting)
                if (!subSuccess) allSuccess = false
            } else {
                val fileSuccess = renameFileFromPlatform(token, owner, repo, platform, item.path, item.sha, targetPath, branch, languageSetting)
                if (!fileSuccess) allSuccess = false
            }
        }
        allSuccess
    } catch (e: Exception) { false }
}

private suspend fun createGitHubRepo(token: String, name: String, desc: String, priv: Boolean): Boolean = withContext(Dispatchers.IO) {
    try {
        val body = JSONObject().apply { put("name", name); put("description", desc); put("private", priv); put("auto_init", true) }.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url("https://api.github.com/user/repos").post(body).addHeader("Authorization", "Bearer $token").build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun createCodebergRepo(token: String, name: String, desc: String, priv: Boolean): Boolean = withContext(Dispatchers.IO) {
    try {
        val body = JSONObject().apply { put("name", name); put("description", desc); put("private", priv); put("auto_init", true) }.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url("https://codeberg.org/api/v1/user/repos").post(body).addHeader("Authorization", "token $token").build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun deleteGitHubRepo(token: String, owner: String, repo: String): Boolean = withContext(Dispatchers.IO) {
    try { httpClient.newCall(Request.Builder().url("https://api.github.com/repos/$owner/$repo").delete().addHeader("Authorization", "Bearer $token").build()).execute().use { it.isSuccessful } } catch (e: Exception) { false }
}

private suspend fun deleteCodebergRepo(token: String, owner: String, repo: String): Boolean = withContext(Dispatchers.IO) {
    try { httpClient.newCall(Request.Builder().url("https://codeberg.org/api/v1/repos/$owner/$repo").delete().addHeader("Authorization", "token $token").build()).execute().use { it.isSuccessful } } catch (e: Exception) { false }
}

private suspend fun renameGitHubRepo(token: String, owner: String, oldName: String, newName: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val body = JSONObject().apply { put("name", newName) }.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url("https://api.github.com/repos/$owner/$oldName").patch(body).addHeader("Authorization", "Bearer $token").build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

private suspend fun renameCodebergRepo(token: String, owner: String, oldName: String, newName: String): Boolean = withContext(Dispatchers.IO) {
    try {
        val body = JSONObject().apply { put("name", newName) }.toString().toRequestBody("application/json".toMediaType())
        httpClient.newCall(Request.Builder().url("https://codeberg.org/api/v1/repos/$owner/$oldName").patch(body).addHeader("Authorization", "token $token").build()).execute().use { it.isSuccessful }
    } catch (e: Exception) { false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReleasesManagementScreen(repo: SimpleRepo, token: String, platform: String, onBack: () -> Unit, onReleaseClick: (FullRelease) -> Unit, languageSetting: String) {
    val scope = rememberCoroutineScope()
    var releases by remember { mutableStateOf<List<FullRelease>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var newTagName by remember { mutableStateOf("") }
    var newReleaseTitle by remember { mutableStateOf("") }
    var isCreating by remember { mutableStateOf(false) }
    var availableTags by remember { mutableStateOf<List<String>>(emptyList()) }
    var showTagDropdown by remember { mutableStateOf(false) }

    fun refresh() {
        isLoading = true
        scope.launch {
            releases = fetchDetailedReleases(repo.owner, repo.name, token, platform)
            availableTags = fetchTags(token, repo.owner, repo.name, platform)
            isLoading = false
        }
    }

    LaunchedEffect(repo) { refresh() }
    BackHandler { onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(repo.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(t("releases", languageSetting), fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    newTagName = ""
                    newReleaseTitle = ""
                    showCreateDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
            }
        } else if (releases.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CloudOff, null, modifier = Modifier.size(64.dp), tint = Color.Gray.copy(alpha = 0.5f))
                    Spacer(Modifier.height(16.dp))
                    Text(t("no_releases", languageSetting), color = Color.Gray)
                }
            }
        } else {
            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Adaptive(300.dp),
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(releases.size, key = { releases[it].id }) { index ->
                    val rel = releases[index]
                    ElevatedCard(
                        onClick = { onReleaseClick(rel) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rel.name.ifEmpty { rel.tagName },
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(rel.tagName, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                }

                                Surface(
                                    color = if (rel.isPreRelease) Color(0xFFFFA000).copy(alpha = 0.1f) else Color(0xFF4CAF50).copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (rel.isPreRelease) "PRE" else "STABLE",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (rel.isPreRelease) Color(0xFFFFA000) else Color(0xFF4CAF50)
                                    )
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(thickness = 0.5.dp, color = Color.Gray.copy(alpha = 0.1f))
                            Spacer(Modifier.height(12.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AttachFile, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                                Spacer(Modifier.width(4.dp))
                                Text("${rel.assets.size} ${t("assets", languageSetting)}", fontSize = 12.sp, color = Color.Gray)

                                Spacer(Modifier.weight(1f))

                                Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        if (showCreateDialog) {
            AlertDialog(
                onDismissRequest = { if (!isCreating) showCreateDialog = false },
                title = { Text(t("create_new_release", languageSetting)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box {
                            OutlinedTextField(
                                value = newTagName,
                                onValueChange = { newTagName = it },
                                label = { Text(t("tag_name", languageSetting)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                trailingIcon = {
                                    if (availableTags.isNotEmpty()) {
                                        IconButton(onClick = { showTagDropdown = !showTagDropdown }) {
                                            Icon(Icons.Default.ArrowDropDown, null)
                                        }
                                    }
                                }
                            )
                            DropdownMenu(
                                expanded = showTagDropdown,
                                onDismissRequest = { showTagDropdown = false }
                            ) {
                                availableTags.forEach { tag ->
                                    DropdownMenuItem(
                                        text = { Text(tag) },
                                        onClick = {
                                            newTagName = tag
                                            if (newReleaseTitle.isEmpty()) newReleaseTitle = tag
                                            showTagDropdown = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = newReleaseTitle,
                            onValueChange = { newReleaseTitle = it },
                            label = { Text(t("release_title", languageSetting)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        enabled = newTagName.isNotBlank() && !isCreating,
                        onClick = {
                            isCreating = true
                            scope.launch {
                                val titleToUse = newReleaseTitle.ifBlank { newTagName }
                                val newRel = createRelease(repo.owner, repo.name, token, platform, newTagName.trim(), titleToUse.trim())
                                if (newRel != null) {
                                    showCreateDialog = false
                                    releases = listOf(newRel) + releases.filter { it.id != newRel.id }
                                    refresh()
                                }
                                isCreating = false
                            }
                        }
                    ) {
                        if (isCreating) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        else Text(t("create", languageSetting))
                    }
                },
                dismissButton = {
                    TextButton(
                        enabled = !isCreating,
                        onClick = { showCreateDialog = false }
                    ) {
                        Text(t("cancel", languageSetting))
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReleaseEditScreen(repo: SimpleRepo, release: FullRelease, token: String, platform: String, onBack: () -> Unit, languageSetting: String) {
    val scope = rememberCoroutineScope()
    var tagName by remember { mutableStateOf(release.tagName) }
    var releaseName by remember { mutableStateOf(release.name) }
    var body by remember { mutableStateOf(release.body) }
    var assets by remember { mutableStateOf(release.assets) }
    var isSaving by remember { mutableStateOf(false) }
    var isUploadingAsset by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showBodyEditor by remember { mutableStateOf(false) }
    var showTagSelector by remember { mutableStateOf(false) }
    var availableTags by remember { mutableStateOf<List<String>>(emptyList()) }
    var isDraggingOver by remember { mutableStateOf(false) }
    var stagedAssetsToDelete by remember { mutableStateOf<Set<String>>(emptySet()) }
    var stagedUploads by remember { mutableStateOf<List<Pair<String, ByteArray>>>(emptyList()) }
    var showCreateTagDialog by remember { mutableStateOf(false) }
    var newTagNameInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    BackHandler { onBack() }

    LaunchedEffect(Unit) {
        availableTags = fetchTags(token, repo.owner, repo.name, platform)
        isLoading = false
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                val bytes = context.contentResolver.openInputStream(uri)?.readBytes()
                if (bytes != null) {
                    val fileName = getFileName(context, uri)
                    stagedUploads = stagedUploads + (fileName to bytes)
                }
            } catch (e: Exception) {
                Toast.makeText(context, t("no_access", languageSetting), Toast.LENGTH_SHORT).show()
            }
        }
    }

    val dragScale by androidx.compose.animation.core.animateFloatAsState(if (isDraggingOver) 1.05f else 1f)

    val hasChanges = tagName != release.tagName || releaseName != release.name || body != release.body || stagedAssetsToDelete.isNotEmpty() || stagedUploads.isNotEmpty()

    Scaffold(
        topBar = {
            MediumTopAppBar(
                title = { Text(t("edit_release", languageSetting), fontWeight = FontWeight.Black) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.DeleteOutline, null, tint = MaterialTheme.colorScheme.error)
                    }
                    if (isSaving) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.5.dp, strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                    } else {
                        TextButton(
                            onClick = {
                                isSaving = true
                                scope.launch {
                                    val metadataSuccess = updateRelease(repo.owner, repo.name, token, platform, release.id, tagName, releaseName, body)
                                    if (metadataSuccess) {
                                        stagedAssetsToDelete.forEach { assetId ->
                                            deleteReleaseAsset(repo.owner, repo.name, token, platform, assetId)
                                        }
                                        stagedUploads.forEach { (name, bytes) ->
                                            uploadReleaseAsset(repo.owner, repo.name, token, platform, release.id, name, bytes)
                                        }
                                        onBack()
                                    } else {
                                        isSaving = false
                                    }
                                }
                            },
                            enabled = hasChanges
                        ) {
                            Text(t("save", languageSetting).uppercase(), fontWeight = FontWeight.Bold, color = if (hasChanges) MaterialTheme.colorScheme.primary else Color.Gray)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
            }
        } else {
            Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(text = "Metadata", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(Modifier.height(16.dp))

                    Box(modifier = Modifier.fillMaxWidth().clickable { showTagSelector = true }) {
                        OutlinedTextField(
                            value = tagName,
                            onValueChange = { },
                            readOnly = true,
                            enabled = false,
                            label = { Text(t("tag_name", languageSetting)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        DropdownMenu(expanded = showTagSelector, onDismissRequest = { showTagSelector = false }) {
                            availableTags.forEach { tag ->
                                DropdownMenuItem(text = { Text(tag) }, onClick = { tagName = tag; showTagSelector = false })
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(t("create_tag_prompt", languageSetting), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
                                onClick = { showCreateTagDialog = true; showTagSelector = false }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = releaseName,
                        onValueChange = { releaseName = it },
                        label = { Text(t("release_title", languageSetting)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = { showBodyEditor = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                    ) {
                        Icon(Icons.Default.Description, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(t("edit_changelog", languageSetting))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = t("assets", languageSetting),
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
            Spacer(Modifier.height(12.dp))

            val infiniteTransition = rememberInfiniteTransition(label = "upload")
            val arrowOffset by infiniteTransition.animateFloat(
                initialValue = 5f,
                targetValue = -5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "arrow"
            )

            Card(
                onClick = { if (!isUploadingAsset) picker.launch("*/*") },
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(dragScale),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isUploadingAsset) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Cloud, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                            Icon(
                                Icons.Default.ArrowUpward,
                                null,
                                modifier = Modifier
                                    .size(24.dp)
                                    .offset(y = arrowOffset.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(t("loading", languageSetting), fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                    } else {
                        Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text(t("add_asset", languageSetting), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            assets.filter { it.id !in stagedAssetsToDelete }.forEach { asset ->
                val isSource = asset.name.endsWith(".zip") || asset.name.endsWith(".tar.gz")
                val isApk = asset.name.endsWith(".apk")

                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isApk) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface)
                ) {
                    ListItem(
                        headlineContent = { Text(asset.name, fontWeight = if (isApk) FontWeight.Bold else FontWeight.Normal) },
                        supportingContent = { Text("${asset.size / 1024} KB") },
                        leadingContent = {
                            Icon(
                                if (isApk) Icons.Default.Android else if (isSource) Icons.Default.Code else Icons.Default.InsertDriveFile,
                                null,
                                tint = if (isApk) Color(0xFF4CAF50) else Color.Gray
                            )
                        },
                        trailingContent = {
                            if (!isSource) {
                                IconButton(onClick = {
                                    stagedAssetsToDelete = stagedAssetsToDelete + asset.id
                                }) { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                }
            }

            if (stagedUploads.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(t("staged_uploads", languageSetting), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                stagedUploads.forEachIndexed { index, (name, bytes) ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                    ) {
                        ListItem(
                            headlineContent = { Text(name) },
                            supportingContent = { Text("${bytes.size / 1024} KB (Staged)") },
                            leadingContent = { Icon(Icons.Default.UploadFile, null, tint = MaterialTheme.colorScheme.primary) },
                            trailingContent = {
                                IconButton(onClick = {
                                    stagedUploads = stagedUploads.filterIndexed { i, _ -> i != index }
                                }) { Icon(Icons.Default.Close, null) }
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                        )
                    }
                }
            }

            Spacer(Modifier.height(40.dp))

            Spacer(Modifier.height(80.dp))
        }
        }
    }

    if (showBodyEditor) {
        Dialog(onDismissRequest = { showBodyEditor = false }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(t("edit_changelog", languageSetting)) },
                            navigationIcon = { IconButton(onClick = { showBodyEditor = false }) { Icon(Icons.Default.Close, null) } },
                            actions = { TextButton(onClick = { showBodyEditor = false }) { Text("OK", fontWeight = FontWeight.Bold) } }
                        )
                    }
                ) { p ->
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        modifier = Modifier.fillMaxSize().padding(p).padding(16.dp).imePadding(),
                        label = { Text(t("body", languageSetting)) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(t("delete_release", languageSetting)) },
            text = { Text(t("delete_release_confirm", languageSetting)) },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        if (deleteRelease(repo.owner, repo.name, token, platform, release.id)) onBack()
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text(t("yes_delete", languageSetting))
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text(t("cancel", languageSetting)) } }
        )
    }

    if (showCreateTagDialog) {
        AlertDialog(
            onDismissRequest = { showCreateTagDialog = false },
            title = { Text(t("create_new_tag", languageSetting)) },
            text = {
                Column {
                    Text(t("enter_tag_name", languageSetting))
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newTagNameInput,
                        onValueChange = { newTagNameInput = it },
                        label = { Text("Tag Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTagNameInput.isNotBlank()) {
                            tagName = newTagNameInput
                            availableTags = availableTags + newTagNameInput
                            showCreateTagDialog = false
                            newTagNameInput = ""
                        }
                    },
                    enabled = newTagNameInput.isNotBlank()
                ) { Text(t("create", languageSetting)) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateTagDialog = false }) { Text(t("cancel", languageSetting)) }
            }
        )
    }
}

@Composable
fun UpdateScreen(
    currentVersion: String,
    newVersion: String,
    changelog: String,
    downloadUrl: String,
    onCancel: () -> Unit,
    languageSetting: String,
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope
) {
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf("") }
    var downloadedFile by remember { mutableStateOf<java.io.File?>(null) }

    BackHandler(onBack = onCancel)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Update,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = t("update_available", languageSetting),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${t("current_version", languageSetting)}: $currentVersion",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${t("new_version", languageSetting)}: $newVersion",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (changelog.isNotBlank()) {
                Text(
                    t("changelog_title", languageSetting),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(12.dp)
                ) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        MarkdownBody(changelog, languageSetting = languageSetting)
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isDownloading) {
                    Text(
                        text = downloadProgress,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                } else {
                    val isDownloaded = downloadedFile != null
                    Button(
                        onClick = {
                            if (isDownloaded) {
                                installApk(context, downloadedFile!!)
                            } else {
                                isDownloading = true
                                scope.launch {
                                    val file = downloadApk(context, "update.apk", downloadUrl, "", languageSetting) { downloadProgress = it }
                                    if (file != null) {
                                        downloadedFile = file
                                    }
                                    isDownloading = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(72.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Icon(if (isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download, null)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = if (isDownloaded) t("install", languageSetting) else t("update_now", languageSetting),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = t("later", languageSetting),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

private suspend fun checkAppUpdate(isCurrentPreRelease: Boolean): AppRelease? = withContext(Dispatchers.IO) {
    try {
        val url = "https://api.github.com/repos/DigitalTechLab/Opi-Store/releases?per_page=10"
        httpClient.newCall(Request.Builder().url(url).addHeader("User-Agent", "OpiStore").build()).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val arr = org.json.JSONArray(resp.body?.string() ?: "[]")
            if (arr.length() == 0) return@withContext null

            var targetObj: org.json.JSONObject? = null
            if (isCurrentPreRelease) {
                targetObj = arr.getJSONObject(0)
            } else {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    if (!obj.optBoolean("prerelease", false)) {
                        targetObj = obj
                        break
                    }
                }
                if (targetObj == null) targetObj = arr.getJSONObject(0)
            }

            val obj = targetObj ?: return@withContext null
            val tag = obj.getString("tag_name")
            val assets = obj.getJSONArray("assets")
            var downloadUrl = ""
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                if (asset.getString("name").endsWith(".apk")) {
                    downloadUrl = asset.getString("browser_download_url")
                    break
                }
            }
            if (downloadUrl.isNotEmpty()) {
                AppRelease(tag, downloadUrl, obj.optBoolean("prerelease", false), obj.optString("body", ""))
            } else null
        }
    } catch (e: Exception) { null }
}

internal fun isNewerVersion(current: String, latest: String): Boolean {
    fun parse(v: String): Pair<List<Int>, String> {
        val clean = v.trim().lowercase().removePrefix("v")
        val parts = clean.split("-")
        val nums = parts[0].split(".").mapNotNull { it.toIntOrNull() }
        val suffix = if (parts.size > 1) parts[1] else ""
        return nums to suffix
    }

    val (curNums, curSuffix) = parse(current)
    val (latNums, latSuffix) = parse(latest)

    for (i in 0 until maxOf(curNums.size, latNums.size)) {
        val c = curNums.getOrElse(i) { 0 }
        val l = latNums.getOrElse(i) { 0 }
        if (l > c) return true
        if (c > l) return false
    }

    if (curSuffix.isNotEmpty() && latSuffix.isEmpty()) return true
    if (curSuffix.isEmpty() && latSuffix.isNotEmpty()) return false

    if (curSuffix.isNotEmpty() && latSuffix.isNotEmpty()) {
        val curS = curSuffix.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
        val latS = latSuffix.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
        return latS > curS
    }

    return false
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceAppPicker(
    githubToken: String,
    codebergToken: String,
    languageSetting: String,
    onDismiss: () -> Unit,
    onImportComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var installedApps by remember { mutableStateOf<List<DeviceAppItem>>(emptyList()) }
    var filteredApps by remember { mutableStateOf<List<DeviceAppItem>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var selectedApp by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val apps = pm.getInstalledPackages(0).map { info ->
                val pkg = info.packageName
                val label = info.applicationInfo?.loadLabel(pm)?.toString() ?: pkg
                val flags = info.applicationInfo?.flags ?: 0
                val isSystem = (flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0 ||
                               (flags and android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                val icon = try { info.applicationInfo?.loadIcon(pm) } catch (e: Exception) { null }
                DeviceAppItem(pkg, label, isSystem, icon)
            }.sortedBy { it.label.lowercase() }
            withContext(Dispatchers.Main) {
                installedApps = apps
                filteredApps = apps
                isLoading = false
            }
        }
    }

    LaunchedEffect(searchQuery, installedApps) {
        filteredApps = if (searchQuery.isBlank()) {
            installedApps
        } else {
            installedApps.filter { it.label.contains(searchQuery, ignoreCase = true) || it.packageName.contains(searchQuery, ignoreCase = true) }
        }
    }

    if (selectedApp != null) {
        LinkRepoDialog(
            githubToken = githubToken,
            codebergToken = codebergToken,
            languageSetting = languageSetting,
            preSelectedPackageName = selectedApp!!.first,
            preSelectedAppName = selectedApp!!.second,
            onDismiss = { selectedApp = null },
            onImportComplete = {
                selectedApp = null
                onImportComplete()
            }
        )
    } else {
        Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
            Scaffold(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) { padding ->
                Column(modifier = Modifier.fillMaxSize().padding(padding).padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(t("import_from_device", languageSetting), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) }
                    }
                    Spacer(Modifier.height(2.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(t("search_hint", languageSetting)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    if (isLoading) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filteredApps, key = { it.packageName }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable { selectedApp = item.packageName to item.label },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (item.icon != null) {
                                            androidx.compose.foundation.Image(painter = rememberAsyncImagePainter(item.icon), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)))
                                        } else {
                                            Icon(Icons.Default.Android, null, modifier = Modifier.size(40.dp), tint = Color.Gray)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(item.label, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                                Spacer(Modifier.width(8.dp))
                                                val (badgeBg, badgeFg) = if (item.isSystemApp) {
                                                    MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                                                }
                                                Surface(
                                                    color = badgeBg,
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (item.isSystemApp) t("system_app", languageSetting) else t("user_app", languageSetting),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = badgeFg,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(item.packageName, fontSize = 12.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkRepoDialog(
    githubToken: String,
    codebergToken: String,
    languageSetting: String,
    preSelectedPackageName: String? = null,
    preSelectedAppName: String? = null,
    onDismiss: () -> Unit,
    onImportComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf(preSelectedAppName ?: "") }
    var searchResults by remember { mutableStateOf<List<OpenSourceApp>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var selectedRepo by remember { mutableStateOf<OpenSourceApp?>(null) }

    var showVerificationDialog by remember { mutableStateOf(false) }
    var verificationStatus by remember { mutableStateOf("") }
    var verificationError by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }

    fun performSearch() {
        if (searchQuery.isBlank()) return
        isLoading = true
        scope.launch {
            try {
                if (searchQuery.startsWith("http")) {
                    val app = fetchAppFromUrl(searchQuery, githubToken, codebergToken)
                    searchResults = if (app != null) listOf(app) else emptyList()
                } else {
                    searchResults = searchMultiSourceApps(searchQuery, githubToken, codebergToken)
                }
            } catch (e: Exception) {} finally { isLoading = false }
        }
    }

    suspend fun verifyAndLink(app: OpenSourceApp) {
        if (preSelectedPackageName == null) {
            selectedRepo = app
            return
        }

        isVerifying = true
        showVerificationDialog = true
        verificationError = null
        verificationStatus = t("verifying", languageSetting)

        try {
            val pm = context.packageManager
            val installedInfo = pm.getPackageInfo(preSelectedPackageName, 0)
            val installedVersion = installedInfo.versionName ?: ""

            verificationStatus = t("checking_version", languageSetting).format(installedVersion)

            val releases = if (app.platform == "GitHub") fetchGitHubReleases(app.owner, app.name, githubToken)
                           else fetchCodebergReleases(app.owner, app.name, codebergToken)

            val matchingRelease = releases.find { it.version.trim().removePrefix("v") == installedVersion.trim().removePrefix("v") }

            if (matchingRelease == null) {
                verificationError = t("version_mismatch", languageSetting).format(installedVersion)
                isVerifying = false
                return
            }

            val apkAsset = matchingRelease.downloadUrl
            if (apkAsset.isBlank()) {
                verificationError = t("no_apk_found", languageSetting)
                isVerifying = false
                return
            }

            verificationStatus = t("downloading", languageSetting)

            val matches = withContext(Dispatchers.IO) {
                try {
                    val tempFile = File(context.cacheDir, "temp_verify.apk")
                    val req = Request.Builder().url(apkAsset).build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@withContext false
                        tempFile.outputStream().use { out -> resp.body?.byteStream()?.copyTo(out) }
                    }

                    withContext(Dispatchers.Main) {
                        verificationStatus = t("verifying", languageSetting)
                    }

                    val info = pm.getPackageArchiveInfo(tempFile.absolutePath, 0)
                    val result = info?.packageName == preSelectedPackageName
                    tempFile.delete()
                    result
                } catch (e: Exception) { false }
            }

            if (matches) {
                val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val metaMapping = prefs.getStringSet("INSTALLED_APPS_META", emptySet())?.toMutableSet() ?: mutableSetOf()
                metaMapping.removeAll { it.startsWith("$preSelectedPackageName|") }
                metaMapping.add("$preSelectedPackageName|${app.platform}|${app.owner}|${app.name}|${matchingRelease.version}")
                prefs.edit().putStringSet("INSTALLED_APPS_META", metaMapping).apply()
                showVerificationDialog = false
                Toast.makeText(context, t("app_imported_success", languageSetting), Toast.LENGTH_SHORT).show()
                onImportComplete()
            } else {
                verificationError = t("package_mismatch", languageSetting)
            }
        } catch (e: Exception) {
            verificationError = t("status_error", languageSetting)
        } finally {
            isVerifying = false
        }
    }

    LaunchedEffect(Unit) {
        if (searchQuery.isNotBlank()) performSearch()
    }

    if (selectedRepo != null && preSelectedPackageName == null) {
        LinkAppDialog(
            repo = selectedRepo!!,
            languageSetting = languageSetting,
            onDismiss = { selectedRepo = null },
            onImportComplete = {
                selectedRepo = null
                onImportComplete()
            }
        )
    } else {
        Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
            Scaffold(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) { padding ->
                Column(modifier = Modifier.fillMaxSize().padding(padding).padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(t("link_with_repo", languageSetting), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) }
                    }
                    Spacer(Modifier.height(2.dp))
                    if (preSelectedAppName == null) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(t("search_repos_to_link", languageSetting)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            singleLine = true,
                            trailingIcon = { IconButton(onClick = { performSearch() }) { Icon(Icons.Default.Search, null) } },
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    if (isLoading) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(searchResults, key = { it.id }) { app ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        if (!isVerifying) scope.launch { verifyAndLink(app) }
                                    },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        AsyncImage(model = app.avatarUrl, contentDescription = null, modifier = Modifier.size(40.dp).clip(CircleShape))
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(app.name, fontWeight = FontWeight.Bold)
                                            Text("${app.platform} • ${app.owner}", fontSize = 12.sp, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVerificationDialog) {
        AlertDialog(
            onDismissRequest = { if (verificationError != null) showVerificationDialog = false },
            title = { Text(if (verificationError != null) "Fehler" else t("verifying", languageSetting)) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    if (verificationError != null) {
                        Icon(Icons.Default.Error, null, tint = Color.Red, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(16.dp))
                        Text(verificationError!!, textAlign = TextAlign.Center)
                    } else {
                        CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                        Spacer(Modifier.height(16.dp))
                        Text(verificationStatus, textAlign = TextAlign.Center)
                    }
                }
            },
            confirmButton = {
                if (verificationError != null) {
                    TextButton(onClick = { showVerificationDialog = false }) { Text("OK") }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkAppDialog(
    repo: OpenSourceApp,
    languageSetting: String,
    onDismiss: () -> Unit,
    onImportComplete: () -> Unit
) {
    val context = LocalContext.current
    var installedApps by remember { mutableStateOf<List<DeviceAppItem>>(emptyList()) }
    var filteredApps by remember { mutableStateOf<List<DeviceAppItem>>(emptyList()) }
    var searchQuery by remember { mutableStateOf(repo.name) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val apps = pm.getInstalledPackages(0).map { info ->
                val pkg = info.packageName
                val label = info.applicationInfo?.loadLabel(pm)?.toString() ?: pkg
                val flags = info.applicationInfo?.flags ?: 0
                val isSystem = (flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0 ||
                               (flags and android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                val icon = try { info.applicationInfo?.loadIcon(pm) } catch (e: Exception) { null }
                DeviceAppItem(pkg, label, isSystem, icon)
            }.sortedBy { it.label.lowercase() }
            withContext(Dispatchers.Main) {
                installedApps = apps
                filteredApps = apps.filter { it.label.contains(repo.name, ignoreCase = true) }
                isLoading = false
            }
        }
    }

    LaunchedEffect(searchQuery, installedApps) {
        filteredApps = if (searchQuery.isBlank()) {
            installedApps
        } else {
            installedApps.filter { it.label.contains(searchQuery, ignoreCase = true) || it.packageName.contains(searchQuery, ignoreCase = true) }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(t("select_app_to_link", languageSetting)) },
                    navigationIcon = { IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 8.dp)) {
                Text(
                    text = "Linking repo: ${repo.name}",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(t("search_apps_hint", languageSetting)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
                Spacer(Modifier.height(8.dp))
                if (isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeCap = StrokeCap.Round, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filteredApps, key = { it.packageName }) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                                    val metaMapping = prefs.getStringSet("INSTALLED_APPS_META", emptySet())?.toMutableSet() ?: mutableSetOf()
                                    metaMapping.removeAll { it.startsWith("${item.packageName}|") }
                                    val relTag = repo.preFetchedReleases?.firstOrNull()?.version ?: ""
                                    metaMapping.add("${item.packageName}|${repo.platform}|${repo.owner}|${repo.name}|$relTag")
                                    prefs.edit().putStringSet("INSTALLED_APPS_META", metaMapping).apply()
                                    Toast.makeText(context, t("app_imported_success", languageSetting), Toast.LENGTH_SHORT).show()
                                    onImportComplete()
                                },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (item.icon != null) {
                                        androidx.compose.foundation.Image(painter = rememberAsyncImagePainter(item.icon), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)))
                                    } else {
                                        Icon(Icons.Default.Android, null, modifier = Modifier.size(40.dp), tint = Color.Gray)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(item.label, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                            Spacer(Modifier.width(8.dp))
                                            val (badgeBg, badgeFg) = if (item.isSystemApp) {
                                                MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                                            }
                                            Surface(
                                                color = badgeBg,
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = if (item.isSystemApp) t("system_app", languageSetting) else t("user_app", languageSetting),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = badgeFg,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(item.packageName, fontSize = 12.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
