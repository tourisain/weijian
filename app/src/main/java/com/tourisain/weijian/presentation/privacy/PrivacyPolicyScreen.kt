package com.tourisain.weijian.presentation.privacy

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.common.PageHeader
import com.tourisain.weijian.presentation.common.navigateStable
import com.tourisain.weijian.presentation.common.popBackStackStable
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.navigation.Screen
import com.tourisain.weijian.presentation.notebook.WeijianTheme
import java.util.Locale

data class ComplianceDocument(
    val id: String,
    val title: String,
    val summary: String,
    val body: String
)

private data class DocumentHeader(
    val titleRes: Int,
    val summaryRes: Int
)

private fun documentHeader(id: String): DocumentHeader = when (id) {
    DOCUMENT_PRIVACY -> DocumentHeader(R.string.compliance_doc_privacy_title, R.string.compliance_doc_privacy_summary)
    DOCUMENT_AGREEMENT -> DocumentHeader(R.string.compliance_doc_agreement_title, R.string.compliance_doc_agreement_summary)
    DOCUMENT_PERSONAL_INFO -> DocumentHeader(R.string.compliance_doc_personal_info_title, R.string.compliance_doc_personal_info_summary)
    DOCUMENT_PERMISSIONS -> DocumentHeader(R.string.compliance_doc_permissions_title, R.string.compliance_doc_permissions_summary)
    DOCUMENT_SHARING -> DocumentHeader(R.string.compliance_doc_sharing_title, R.string.compliance_doc_sharing_summary)
    DOCUMENT_CHILDREN -> DocumentHeader(R.string.compliance_doc_children_title, R.string.compliance_doc_children_summary)
    else -> DocumentHeader(R.string.compliance_doc_developer_title, R.string.compliance_doc_developer_summary)
}

private data class ConsentCopy(
    val title: String,
    val description: String,
    val acceptance: String,
    val choiceHint: String
)

private const val DOCUMENT_PRIVACY = "privacy"
private const val DOCUMENT_AGREEMENT = "agreement"
private const val DOCUMENT_PERSONAL_INFO = "personal_info"
private const val DOCUMENT_PERMISSIONS = "permissions"
private const val DOCUMENT_SHARING = "sharing"
private const val DOCUMENT_CHILDREN = "children"
private const val DOCUMENT_DEVELOPER = "developer"

object ComplianceDocuments {
    fun all(context: Context, language: String = Locale.getDefault().language): List<ComplianceDocument> = when (language) {
        "en" -> englishDocuments(context)
        "fr" -> frenchDocuments(context)
        else -> chineseDocuments(context)
    }

    fun find(context: Context, id: String, language: String = Locale.getDefault().language): ComplianceDocument {
        val documents = all(context, language)
        return documents.firstOrNull { it.id == id } ?: documents.first()
    }

    private fun chineseDocuments(context: Context): List<ComplianceDocument> = listOf(
        ComplianceDocument(
            id = DOCUMENT_PRIVACY,
            title = context.getString(R.string.compliance_doc_privacy_title),
            summary = context.getString(R.string.compliance_doc_privacy_summary),
            body = """
                生效日期：2026年6月13日
                应用名称：微简
                开发者名称：Tourisain
                联系邮箱：tourisain@163.com
                备案信息：青ICP备案026000119号-2A

                一、产品定位
                微简是一款离线优先的笔记与本地生活记录工具。核心内容默认存储在您的设备本地。除非您主动使用分享、导出、WebDAV 备份或问题反馈等功能，微简不会主动上传您的笔记、附件或错误日志。
                在您点击“同意隐私政策和用户协议并继续”之前，微简不会读取 Android ID，不会生成本机设备码，不会读取 IMEI、IMSI、MAC 地址、OAID、MEID、ICCID、SN、SUPI、SUCI、本机电话号码、联系人、通话记录、日历、短信、位置、剪切板、图片、音视频内容。

                二、我们处理的信息
                1. 您主动创建的内容：笔记、笔记本分区、附件路径、头像路径、应用设置。
                2. 账号信息：无。微简不需要注册或登录账号，因此不采集用户名、邮箱或密码。
                3. 备份与同步配置：当您主动配置 WebDAV 时，会在本机保存服务器地址、用户名和密码，用于您发起的备份或恢复。
                4. 错误日志：仅在本地生成，用于定位崩溃或异常。只有您主动点击分享或导出时才会离开设备。
                5. 设备标识信息：仅在您同意隐私政策和用户协议后，应用才会读取 Android ID 并生成本地设备指纹，用于建立本机用户 ID 和数据归属识别。该信息默认只保存在本机，不用于广告、画像或营销。
                6. 安全环境信息：无。应用不再进行 Hook、Root、Frida 或调试器检测。
                7. 版本检查信息：仅在您同意本政策后，应用才会访问官网的版本配置文件，获取最新版本号、版本名称、更新说明、发布日期与更新包的 SHA-256 校验值。不读取、不传输任何设备标识或您的个人内容。

                三、使用目的
                我们处理上述信息仅用于保存和展示您的记录、执行本地搜索、备份恢复、提醒通知、本机用户识别、本地隐私锁和问题排查。

                四、共享、转让和公开披露
                微简默认不向第三方共享、转让或公开披露您的个人信息。以下情况由您主动触发：使用系统分享面板、导出备份文件、配置 WebDAV 服务器、向开发者发送错误日志或反馈邮件。法律法规另有要求时，我们会在必要范围内配合。

                五、保存期限与删除
                本地数据由您控制，直到您在应用内删除、清空应用数据或卸载应用。备份文件由您自行保存和删除。备份和导出文件请您自行定期清理。

                六、您的权利
                您可以在应用内访问、更正、删除、导出和恢复数据。您可以关闭权限、删除本地数据、清除应用数据或卸载应用来撤回授权。需要协助时可发送邮件至 tourisain@163.com。

                七、未成年人保护
                微简不面向未满 14 周岁的儿童提供专门服务。未成年人使用前应取得监护人同意，并由监护人指导合理使用。

                八、政策更新
                如隐私政策发生重要变化，应用会在合适位置提示您重新阅读并确认。
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_AGREEMENT,
            title = context.getString(R.string.compliance_doc_agreement_title),
            summary = context.getString(R.string.compliance_doc_agreement_summary),
            body = """
                欢迎使用微简。使用本应用前，请您阅读并同意本协议和隐私政策。

                一、服务内容
                微简提供本地笔记、笔记本分区、搜索、备份恢复、提醒和隐私锁等功能。部分功能可能依赖系统权限或您自行配置的 WebDAV 服务。

                二、用户责任
                您应合法使用本应用，不得利用微简记录、传播违法违规内容，不得攻击、破解、逆向或干扰应用正常运行。您应自行妥善保管本地设备、隐私锁密码、备份文件和 WebDAV 账号。

                三、数据与备份
                微简默认将数据保存在本机。卸载应用、清除数据、设备损坏或误删文件可能导致数据丢失。建议您定期导出或备份重要内容。

                四、免费使用
                微简永久免费，不设付费档位、不需要注册账号、不使用激活码。全部功能均在本机解锁，不构成任何线上账号权益承诺。

                五、服务变更
                开发者可在不影响您本地数据控制权的前提下优化、调整或下线部分功能。涉及重要权益变化时，将尽量在应用内提示。

                六、联系我们
                开发者名称：Tourisain
                邮箱：tourisain@163.com
                备案信息：青ICP备案026000119号-2A
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_PERSONAL_INFO,
            title = context.getString(R.string.compliance_doc_personal_info_title),
            summary = context.getString(R.string.compliance_doc_personal_info_summary),
            body = """
                1. 笔记、笔记本分区：用于展示、编辑、搜索和统计，默认保存在本机数据库。
                2. 图片、音频或附件路径：用于在记录中引用附件，默认保存在本机或您选择的位置。
                3. 用户名、头像路径、头像框：用于个人中心展示。
                4. 隐私锁密码：用于本地隐私保护。请妥善保存，开发者无法找回。
                5. WebDAV 地址、用户名和密码：仅在您主动配置云备份时保存，用于连接您指定的服务器。
                6. 错误日志：用于排查崩溃和异常，默认只保存在本机。
                7. 应用设置：语言、主题、布局、提醒、字体、退出确认等，用于提供个性化体验。
                8. Android ID / 本地设备指纹：仅在您点击“同意隐私政策和用户协议并继续”后读取和生成，用于本机用户 ID 与数据归属识别；默认只保存在本机。
                9. 其他检测结果：无。应用不进行 Hook、Root、调试器或专业分析工具检测。
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_PERMISSIONS,
            title = context.getString(R.string.compliance_doc_permissions_title),
            summary = context.getString(R.string.compliance_doc_permissions_summary),
            body = """
                网络权限：用于访问您配置的 WebDAV 服务器、检查官网版本更新，或执行您主动触发的其他网络功能。版本检查在您同意本政策后才会进行，且每 24 小时最多一次。
                更新包下载：只有在您主动点击「立即更新」后，应用才会从官网下载新版本安装包到本机私有缓存目录，按官网公布的 SHA-256 校验完整性，并通过系统安装界面交由您确认安装。应用自身不执行、不加载任何下载下来的代码。
                文件查看与修改授权：当您选择头像图片、导入备份文件或保存备份文件时，微简会先以弹窗明确说明访问目的、访问范围和拒绝影响；只有您点击同意继续后，才会打开系统文件选择器或保存界面。微简只读取您主动选择的文件，或只写入您主动选择的保存位置，不扫描相册、目录或其他文件。
                通知权限：用于提醒。关闭后不会影响记录功能，但提醒可能无法显示。
                精确闹钟权限：用于按您设置的时间触发本地提醒。关闭后提醒可能延迟。

                微简不会在未告知的情况下申请与当前功能无关的权限。不同 Android 版本的权限名称和授权入口可能不同，请以系统弹窗为准。
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_SHARING,
            title = context.getString(R.string.compliance_doc_sharing_title),
            summary = context.getString(R.string.compliance_doc_sharing_summary),
            body = """
                默认共享情况：微简默认不向广告、统计或画像平台共享您的个人信息。

                您主动触发的共享：
                1. 系统分享面板：您分享笔记、日志或文件时，内容会交给您选择的目标应用处理。
                2. WebDAV：您配置并执行备份时，备份文件会传输到您指定的服务器。
                3. 问题反馈：您主动发送邮件或分享错误日志时，相关内容会发送给您选择的邮箱或应用。

                主要技术组件：
                AndroidX、Jetpack Compose、Room、DataStore、Hilt、WorkManager、Coil、Gson、OkHttp。这些组件用于界面、数据库、依赖注入、本地图片显示、备份和官网版本检查的网络请求，不用于广告投放或用户画像。
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_CHILDREN,
            title = context.getString(R.string.compliance_doc_children_title),
            summary = context.getString(R.string.compliance_doc_children_summary),
            body = """
                微简不是专门面向未满 14 周岁儿童的产品，也不会主动识别儿童身份或面向儿童建立画像。

                未成年人使用微简前，应由监护人阅读并同意用户协议和隐私政策。监护人如发现儿童在未获同意的情况下使用或保存了不适宜内容，可在设备上删除相关内容、清除应用数据或卸载应用。

                如需开发者协助，请联系 tourisain@163.com。
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_DEVELOPER,
            title = context.getString(R.string.compliance_doc_developer_title),
            summary = context.getString(R.string.compliance_doc_developer_summary),
            body = """
                应用名称：微简
                开发者名称：Tourisain
                联系邮箱：tourisain@163.com
                备案信息：青ICP备案026000119号-2A
                应用定位：离线优先的笔记与本地生活记录工具
                数据默认保存位置：用户设备本地
            """.trimIndent()
        )
    )

    private fun englishDocuments(context: Context): List<ComplianceDocument> = listOf(
        ComplianceDocument(
            id = DOCUMENT_PRIVACY,
            title = context.getString(R.string.compliance_doc_privacy_title),
            summary = context.getString(R.string.compliance_doc_privacy_summary),
            body = """
                Effective date: June 13, 2026
                App name: Weijian
                Developer name: Tourisain
                Contact email: tourisain@163.com
                Filing record: ICP Filing No. 026000119-2A (Qinghai)

                1. Product positioning
                Weijian is an offline-first notes and life-log app. Your core content is stored locally on your device by default. Unless you actively use sharing, export, WebDAV backup, or feedback features, Weijian does not actively upload your notes, attachments, or error logs.
                Before you tap "Agree to Privacy Policy and Continue", Weijian does not read Android ID, generate a device code, read IMEI, IMSI, MAC address, OAID, MEID, ICCID, SN, SUPI, SUCI, phone number, contacts, call logs, calendar, SMS, location, clipboard, photos, audio, or video content.

                2. Information we process
                Content you create: notes, notebooks, tags, attachment paths, avatar paths, and app settings.
                Account data: none. Weijian requires no registration or login, so no username, email address, or password is collected.
                Backup and sync configuration: if you configure WebDAV, the server address, username, and password are saved locally for backup and restore actions you initiate.
                Error logs: logs are generated locally for crash and issue diagnosis. They leave your device only when you actively share or export them.
                Device identifier data: only after you agree to the Privacy Policy and User Agreement, the app reads Android ID and generates a local device fingerprint for local user ID creation and data ownership matching. It is stored locally by default and is not used for ads, profiling, or marketing.
                Security environment data: none. The app no longer checks for Hook, root, Frida, or debuggers.
7. Version check data: only after you agree to this policy does the app read the official version configuration file, obtaining the latest version number, version name, release notes, publication date, and the SHA-256 checksum of the update package. No device identifier or personal content is read or transmitted.

                3. Purposes
                We process this information only to save and display your records, run local search, perform backup and restore, show reminders, identify the local device user, protect local privacy lock features, and troubleshoot issues.

                4. Sharing, transfer, and disclosure
                Weijian does not share, transfer, or publicly disclose your personal information by default. Sharing may occur only when you actively use the system share sheet, export backup files, configure WebDAV, or send feedback and logs to the developer. Where laws and regulations require disclosure, we will cooperate within the necessary scope.

                5. Retention and deletion
                Local data is controlled by you and remains until you delete it in the app, clear app data, or uninstall the app. Backup files are stored and deleted by you. Please clean up backups and exported files as needed.

                6. Your rights
                You can access, correct, delete, export, and restore your data in the app. You may disable permissions, delete local data, clear app data, or uninstall the app to withdraw authorization. For assistance, contact tourisain@163.com.

                7. Minors
                Weijian is not specifically directed to children under 14. Minors should use it with guardian consent and guidance.

                8. Updates
                If this privacy policy changes materially, the app will prompt you to read and confirm it again where appropriate.
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_AGREEMENT,
            title = context.getString(R.string.compliance_doc_agreement_title),
            summary = context.getString(R.string.compliance_doc_agreement_summary),
            body = """
                Welcome to Weijian. Before using this app, please read and agree to this agreement and the Privacy Policy.

                1. Service content
                Weijian provides local notes, notebooks, tags, backlinks, search, backup and restore, reminders, and a privacy lock. Some features may require system permissions or a WebDAV service configured by you.

                2. User responsibility
                You must use this app legally and may not use Weijian to record or distribute illegal content, attack the app, crack it, reverse engineer it, or interfere with normal operation. You are responsible for protecting your device, privacy lock password, backup files, and WebDAV account.

                3. Data and backups
                Weijian stores data locally by default. Uninstalling the app, clearing data, device damage, or accidental deletion may cause data loss. Please export or back up important content regularly.

                4. Free to use
                Weijian is free forever: there is no paid tier, no activation code, and no account registration. Every feature is unlocked locally and does not represent an online account entitlement.

                5. Service changes
                The developer may optimize, adjust, or remove some features while respecting your control over local data. Important changes affecting your rights will be shown in the app when possible.

                6. Contact
                Developer name: Tourisain
                Email: tourisain@163.com
                Filing record: ICP Filing No. 026000119-2A (Qinghai)
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_PERSONAL_INFO,
            title = context.getString(R.string.compliance_doc_personal_info_title),
            summary = context.getString(R.string.compliance_doc_personal_info_summary),
            body = """
                1. Notes, notebooks, tags, and the links between notes: used for display, editing, search, classification, backup, restore, and basic statistics; stored in the local database by default.
                2. Image, audio, or attachment paths: used to reference attachments in records; stored locally or in the location you choose.
                3. Username, avatar path, and avatar frame: used for the profile page display.
                4. Privacy lock password: used for local privacy protection. Please keep it safe; the developer cannot recover it.
                5. WebDAV address, username, and password: saved only when you configure cloud backup, and used to connect to the server you choose.
                6. Error logs: used for crash and exception diagnosis; stored locally by default.
                7. App settings: language, theme, layout, reminders, font, exit confirmation, and similar preferences used to personalize the app.
                8. Android ID / local device fingerprint: read and generated only after you tap "Agree to Privacy Policy and Continue"; used for local user ID and data ownership matching; stored locally by default.
                9. Other check results: none. The app does not detect Hook, root, debugger, or analysis-tool risks.
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_PERMISSIONS,
            title = context.getString(R.string.compliance_doc_permissions_title),
            summary = context.getString(R.string.compliance_doc_permissions_summary),
            body = """
                Network permission: used for WebDAV servers you configure, to check the official website for a version update, or for other network actions you actively trigger. The version check only runs after you agree to this policy, and at most once every 24 hours.
Update package download: only after you tap "Update now" does the app download the new package from the official website into its private cache directory, verify it against the SHA-256 published by the official site, and hand it to the system installer for your confirmation. The app itself never executes or loads any downloaded code.
                File view and modification authorization: when you choose an avatar image, import a backup file, or save a backup file, Weijian first shows a dialog explaining the purpose, scope, and effect of rejection. Only after you agree will the app open the system file picker or save screen. Weijian reads only the file you choose or writes only to the location you choose; it does not scan albums, folders, or other files.
                Notification permission: reserved for local app notices that you actively enable. Turning it off does not affect writing notes.
                Exact alarm permission: used to trigger local reminders at the time you set. Turning it off may delay reminders.

                Weijian will not request permissions unrelated to the current feature without explanation. Permission names and system dialogs vary by Android version; please follow the system prompt.
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_SHARING,
            title = context.getString(R.string.compliance_doc_sharing_title),
            summary = context.getString(R.string.compliance_doc_sharing_summary),
            body = """
                Default sharing: Weijian does not share your personal information with advertising, analytics, or profiling platforms by default.

                Sharing you initiate:
                1. System share sheet: when you share notes, logs, or files, the selected target app processes the content.
                2. WebDAV: when you configure and run backup, backup files are transferred to the server you choose.
                3. Feedback: when you send email or share error logs, the related content is sent through the email client or app you choose.

                Main technical components:
                AndroidX, Jetpack Compose, Room, DataStore, Hilt, WorkManager, Coil, Gson, and OkHttp. These components support UI, database, dependency injection, local image display, backup, and the network request for the official version check. They are not used for advertising or profiling.
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_CHILDREN,
            title = context.getString(R.string.compliance_doc_children_title),
            summary = context.getString(R.string.compliance_doc_children_summary),
            body = """
                Weijian is not a product specifically directed to children under 14, and it does not actively identify children or build profiles for children.

                Minors should use Weijian only after a guardian has read and agreed to the User Agreement and Privacy Policy. If a guardian finds that a child has used the app without consent or saved unsuitable content, the guardian may delete the content, clear app data, or uninstall the app on the device.

                For assistance, contact tourisain@163.com.
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_DEVELOPER,
            title = context.getString(R.string.compliance_doc_developer_title),
            summary = context.getString(R.string.compliance_doc_developer_summary),
            body = """
                App name: Weijian
                Developer name: Tourisain
                Contact email: tourisain@163.com
                Filing record: ICP Filing No. 026000119-2A (Qinghai)
                App positioning: offline-first notes and life-log tool
                Default data location: user's local device
            """.trimIndent()
        )
    )

    private fun frenchDocuments(context: Context): List<ComplianceDocument> = listOf(
        ComplianceDocument(
            id = DOCUMENT_PRIVACY,
            title = context.getString(R.string.compliance_doc_privacy_title),
            summary = context.getString(R.string.compliance_doc_privacy_summary),
            body = """
                Date d'entree en vigueur : 13 juin 2026
                Nom de l'application : Weijian
                Nom du developpeur : Tourisain
                E-mail : tourisain@163.com
                Enregistrement : ICP n° 026000119-2A (Qinghai)

                1. Positionnement du produit
                Weijian est un outil local de notes et de suivi de vie, concu d'abord pour un usage hors ligne. Le contenu principal est stocke localement sur votre appareil par defaut. Sauf si vous utilisez volontairement le partage, l'exportation, la sauvegarde WebDAV ou le retour d'information, Weijian ne televerse pas activement vos notes, pieces jointes ou journaux d'erreur.
                Avant que vous touchiez "Accepter la confidentialite et continuer", Weijian ne lit pas l'Android ID, ne genere pas de code appareil, ne lit pas l'IMEI, l'IMSI, l'adresse MAC, l'OAID, le MEID, l'ICCID, le SN, le SUPI, le SUCI, le numero de telephone, les contacts, appels, calendrier, SMS, position, presse-papiers, photos, contenus audio ou video.

                2. Informations traitees
                Contenu cree par vous : notes, carnets, etiquettes, chemins de pieces jointes, chemins d'avatar et parametres de l'application.
                Donnees de compte : aucune. Weijian ne demande ni inscription ni connexion, donc aucun nom d'utilisateur, adresse e-mail ou mot de passe n'est collecte.
                Configuration de sauvegarde : lorsque vous configurez WebDAV, l'adresse du serveur, le nom d'utilisateur et le mot de passe sont enregistres localement pour les sauvegardes ou restaurations que vous lancez.
                Journaux d'erreur : generes localement pour diagnostiquer les incidents. Ils quittent l'appareil uniquement si vous les partagez ou les exportez volontairement.
                Identifiant Android / empreinte locale : lus et generes uniquement apres votre accord, pour l'identifiant utilisateur local et le rattachement des donnees.
                Environnement de securite : aucun. L'application ne verifie plus les signes d'execution Hook, Root, Frida ou debogueur.
7. Donnees de verification de version : apres votre accord seulement, l'application lit le fichier de configuration des versions du site officiel pour obtenir le numero de version, le nom de version, les notes de version, la date de publication et la valeur SHA-256 du paquet de mise a jour. Aucun identifiant d'appareil ni contenu personnel n'est lu ni transmis.

                3. Finalites
                Ces informations servent uniquement a enregistrer et afficher vos donnees, effectuer la recherche locale, classer les notes, sauvegarder et restaurer, identifier l'utilisateur local, proteger le verrouillage prive et diagnostiquer les problemes.

                4. Partage, transfert et divulgation
                Weijian ne partage, ne transfere et ne divulgue pas publiquement vos informations personnelles par defaut. Le partage peut avoir lieu lorsque vous utilisez la feuille de partage systeme, exportez une sauvegarde, configurez WebDAV ou envoyez des retours et journaux au developpeur. Lorsque la loi l'exige, nous cooperons dans la limite necessaire.

                5. Conservation et suppression
                Les donnees locales sont sous votre controle jusqu'a suppression dans l'application, effacement des donnees de l'application ou desinstallation. Les fichiers de sauvegarde sont conserves et supprimes par vous. Veuillez nettoyer regulierement les sauvegardes et les fichiers exportes.

                6. Vos droits
                Vous pouvez consulter, corriger, supprimer, exporter et restaurer vos donnees dans l'application. Vous pouvez desactiver les autorisations, supprimer les donnees locales, effacer les donnees de l'application ou desinstaller l'application pour retirer votre autorisation. Pour obtenir de l'aide, contactez tourisain@163.com.

                7. Mineurs
                Weijian n'est pas specialement destine aux enfants de moins de 14 ans. Les mineurs doivent l'utiliser avec l'accord et l'accompagnement d'un responsable legal.

                8. Mise a jour de la politique
                En cas de modification importante de cette politique, l'application vous invitera a la relire et a la confirmer lorsque necessaire.
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_AGREEMENT,
            title = context.getString(R.string.compliance_doc_agreement_title),
            summary = context.getString(R.string.compliance_doc_agreement_summary),
            body = """
                Bienvenue dans Weijian. Avant d'utiliser l'application, veuillez lire et accepter ces conditions ainsi que la Politique de confidentialite.

                1. Service fourni
                Weijian fournit des notes, carnets, etiquettes, liens entre notes, recherche, sauvegarde et restauration, verrouillage prive et rappels. Certaines fonctions peuvent dependre des autorisations systeme ou d'un service WebDAV que vous configurez.

                2. Responsabilite de l'utilisateur
                Vous devez utiliser l'application legalement. Vous ne devez pas l'utiliser pour enregistrer ou diffuser du contenu illegal, attaquer, contourner, decompiler ou perturber l'application. Vous etes responsable de votre appareil, du mot de passe du verrouillage prive, des sauvegardes et du compte WebDAV.

                3. Donnees et sauvegardes
                Weijian stocke les donnees localement par defaut. La desinstallation, l'effacement des donnees, une panne d'appareil ou une suppression accidentelle peuvent entrainer une perte de donnees. Sauvegardez regulierement les contenus importants.

                4. Utilisation gratuite
                Weijian est gratuit pour toujours : aucune formule payante, aucun code d'activation et aucune inscription. Toutes les fonctions sont deverrouillees localement et ne constituent pas un droit associe a un compte en ligne.

                5. Changements de service
                Le developpeur peut optimiser, ajuster ou retirer certaines fonctions tout en respectant votre controle des donnees locales. Les changements importants seront signales dans l'application lorsque possible.

                6. Contact
                Nom du developpeur : Tourisain
                E-mail : tourisain@163.com
                Enregistrement : ICP n° 026000119-2A (Qinghai)
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_PERSONAL_INFO,
            title = context.getString(R.string.compliance_doc_personal_info_title),
            summary = context.getString(R.string.compliance_doc_personal_info_summary),
            body = """
                1. Notes, carnets, etiquettes et liens entre notes : utilises pour l'affichage, l'edition, la recherche, le classement, la sauvegarde, la restauration et les statistiques de base ; stockes dans la base locale par defaut.
                2. Chemins d'images ou pieces jointes : utilises pour referencer les pieces jointes dans les enregistrements ; stockes localement ou a l'emplacement choisi.
                3. Nom d'utilisateur, chemin d'avatar et cadre d'avatar : utilises dans l'affichage du profil.
                4. Mot de passe du verrouillage prive : utilise pour la protection locale. Conservez-le soigneusement ; le developpeur ne peut pas le recuperer.
                5. Adresse WebDAV, nom d'utilisateur et mot de passe : enregistres uniquement si vous configurez la sauvegarde cloud, pour se connecter au serveur choisi.
                6. Journaux d'erreur : utilises pour diagnostiquer les incidents ; stockes localement par defaut.
                7. Parametres : langue, theme, disposition, police, confirmation de sortie et preferences similaires.
                8. Android ID / empreinte locale : lus et generes uniquement apres "Accepter la confidentialite et continuer" ; utilises pour l'identifiant utilisateur local et le rattachement des donnees ; stockes localement par defaut.
                9. Autres resultats de verification : aucun. L'application ne detecte pas les risques Hook, Root, debogueur ou outils d'analyse.
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_PERMISSIONS,
            title = context.getString(R.string.compliance_doc_permissions_title),
            summary = context.getString(R.string.compliance_doc_permissions_summary),
            body = """
                Autorisation reseau : utilisee pour les serveurs WebDAV que vous configurez, pour verifier la version sur le site officiel, ou pour les actions reseau declenchees par vous. La verification de version n'a lieu qu'apres votre accord, et au plus une fois toutes les 24 heures.
Telechargement du paquet de mise a jour : uniquement apres avoir appuye sur « Mettre a jour », l'application telecharge le nouveau paquet depuis le site officiel dans son repertoire de cache prive, verifie son integrite avec la valeur SHA-256 publiee par le site, puis le confie a l'installateur systeme pour votre confirmation. L'application n'execute ni ne charge elle-meme le code telecharge.
                Autorisation de consultation et modification de fichiers : lorsque vous choisissez une image d'avatar, importez une sauvegarde ou enregistrez une sauvegarde, Weijian affiche d'abord une fenetre expliquant la finalite, la portee et l'effet du refus. Le selecteur ou l'ecran d'enregistrement du systeme ne s'ouvre qu'apres votre accord. Weijian lit uniquement le fichier choisi ou ecrit uniquement a l'emplacement choisi ; il ne parcourt pas les albums, dossiers ou autres fichiers.
                Notifications : reservees aux avis locaux que vous activez explicitement. La desactivation n'empeche pas l'ecriture de notes.
                Alarmes exactes : reservees aux avis locaux que vous activez explicitement. La desactivation peut retarder ces avis.

                Weijian ne demandera pas d'autorisations sans rapport avec la fonction utilisee sans explication. Les noms et fenetres systeme varient selon la version d'Android.
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_SHARING,
            title = context.getString(R.string.compliance_doc_sharing_title),
            summary = context.getString(R.string.compliance_doc_sharing_summary),
            body = """
                Partage par defaut : Weijian ne partage pas vos informations personnelles avec des plateformes publicitaires, statistiques ou de profilage par defaut.

                Partages que vous declenchez :
                1. Feuille de partage systeme : lorsque vous partagez des notes ou fichiers, l'application cible choisie traite le contenu.
                2. WebDAV : lorsque vous configurez et lancez une sauvegarde, les fichiers sont transferes vers le serveur choisi.
                3. Retour d'information : lorsque vous envoyez un e-mail ou partagez des journaux d'erreur, le contenu est transmis via l'application ou le client de messagerie choisi.

                Principaux composants techniques :
                AndroidX, Jetpack Compose, Room, DataStore, Hilt, WorkManager, Coil, Gson et OkHttp. Ils servent a l'interface, la base de donnees, l'injection de dependances, l'affichage local des images, les sauvegardes et la requete reseau de verification de version. Ils ne servent pas a la publicite ni au profilage.
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_CHILDREN,
            title = context.getString(R.string.compliance_doc_children_title),
            summary = context.getString(R.string.compliance_doc_children_summary),
            body = """
                Weijian n'est pas un produit specialement destine aux enfants de moins de 14 ans et ne cherche pas activement a identifier les enfants ni a creer des profils d'enfants.

                Les mineurs doivent utiliser Weijian apres lecture et accord des conditions et de la politique de confidentialite par un responsable legal. Si un responsable constate une utilisation sans accord ou un contenu inadapte, il peut supprimer le contenu, effacer les donnees de l'application ou desinstaller l'application.

                Pour toute aide, contactez tourisain@163.com.
            """.trimIndent()
        ),
        ComplianceDocument(
            id = DOCUMENT_DEVELOPER,
            title = context.getString(R.string.compliance_doc_developer_title),
            summary = context.getString(R.string.compliance_doc_developer_summary),
            body = """
                Nom de l'application : Weijian
                Nom du developpeur : Tourisain
                E-mail : tourisain@163.com
                Enregistrement : ICP n° 026000119-2A (Qinghai)
                Positionnement : outil local de notes et de suivi de vie, hors ligne d'abord
                Emplacement par defaut des donnees : appareil local de l'utilisateur
            """.trimIndent()
        )
    )
}

private fun consentCopy(language: String, context: Context): ConsentCopy = when (language) {
    "en" -> ConsentCopy(
        title = context.getString(R.string.compliance_consent_title),
        description = context.getString(R.string.compliance_consent_description),
        acceptance = context.getString(R.string.compliance_consent_acceptance),
        choiceHint = context.getString(R.string.compliance_consent_choice_hint)
    )
    "fr" -> ConsentCopy(
        title = context.getString(R.string.compliance_consent_title),
        description = context.getString(R.string.compliance_consent_description),
        acceptance = context.getString(R.string.compliance_consent_acceptance),
        choiceHint = context.getString(R.string.compliance_consent_choice_hint)
    )
    else -> ConsentCopy(
        title = context.getString(R.string.compliance_consent_title),
        description = context.getString(R.string.compliance_consent_description),
        acceptance = context.getString(R.string.compliance_consent_acceptance),
        choiceHint = context.getString(R.string.compliance_consent_choice_hint)
    )
}

@Composable
fun PrivacyConsentScreen(
    onAccept: () -> Unit,
    onExit: () -> Unit
) {
    val language = LocalConfiguration.current.locales[0]?.language ?: Locale.getDefault().language
    val context = LocalContext.current
    val documents = remember(language, context) { ComplianceDocuments.all(context, language) }
    val copy = remember(language, context) { consentCopy(language, context) }
    var accepted by remember { mutableStateOf(false) }

    BackHandler(onBack = onExit)

    Scaffold(
        containerColor = WeijianTheme.Background,
        bottomBar = {
            Surface(
                color = WeijianTheme.Background,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = copy.choiceHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = WeijianTheme.SecondaryText
                    )
                    Surface(color = WeijianTheme.White, shape = RoundedCornerShape(18.dp)) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = accepted, onCheckedChange = { accepted = it })
                            Text(
                                text = copy.acceptance,
                                style = MaterialTheme.typography.bodyMedium,
                                color = WeijianTheme.PrimaryText,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Button(
                        onClick = onAccept,
                        enabled = accepted,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.agree_and_continue))
                    }
                    OutlinedButton(
                        onClick = onExit,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.disagree_and_exit), color = WeijianTheme.Destructive)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(WeijianTheme.Background)
                .padding(padding),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = copy.title,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = WeijianTheme.PrimaryText
                    )
                    Text(
                        text = copy.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WeijianTheme.SecondaryText
                    )
                }
            }

            item {
                Surface(color = WeijianTheme.White, shape = RoundedCornerShape(18.dp)) {
                    Column {
                        documents.forEachIndexed { index, document ->
                            ComplianceSummaryRow(document)
                            if (index != documents.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 16.dp),
                                    color = WeijianTheme.Separator
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    documents.forEach { document ->
                        Surface(color = WeijianTheme.White, shape = RoundedCornerShape(18.dp)) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = document.title,
                                    color = WeijianTheme.PrimaryText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = document.body,
                                    color = WeijianTheme.PrimaryText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

        }
    }
}

@Composable
fun ComplianceCenterScreen(navController: NavController) {
    val language = LocalConfiguration.current.locales[0]?.language ?: Locale.getDefault().language
    val context = LocalContext.current
    val documents = remember(language, context) { ComplianceDocuments.all(context, language) }

    Scaffold(
        containerColor = WeijianTheme.Background,
        topBar = {}
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(WeijianTheme.Background)
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PageHeader(
                        title = stringResource(R.string.about_privacy),
                        onBack = { navController.popBackStackStable(Screen.Settings.route) }
                    )
                    val developerLine = when (language) {
                        "en" -> stringResource(R.string.compliance_developer_name_line)
                        "fr" -> stringResource(R.string.compliance_developer_name_line)
                        else -> stringResource(R.string.compliance_developer_name_line)
                    }
                    val emailLine = when (language) {
                        "en" -> stringResource(R.string.compliance_contact_email_line)
                        "fr" -> stringResource(R.string.compliance_contact_email_line)
                        else -> stringResource(R.string.compliance_contact_email_line)
                    }
                    Text(developerLine, color = WeijianTheme.SecondaryText)
                    Text(emailLine, color = WeijianTheme.SecondaryText)
                    Text(stringResource(R.string.icp_record_number), color = WeijianTheme.TertiaryText)
                }
            }
            item {
                Surface(color = WeijianTheme.White, shape = RoundedCornerShape(18.dp)) {
                    Column {
                        documents.forEachIndexed { index, document ->
                            ComplianceSummaryRow(
                                document = document,
                                onClick = { navController.navigateStable(Screen.ComplianceDocument.createRoute(document.id)) }
                            )
                            if (index != documents.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 16.dp),
                                    color = WeijianTheme.Separator
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComplianceDocumentScreen(navController: NavController, documentId: String) {
    val language = LocalConfiguration.current.locales[0]?.language ?: Locale.getDefault().language
    val context = LocalContext.current
    val document = remember(documentId, language, context) { ComplianceDocuments.find(context, documentId, language) }

    Scaffold(
        containerColor = WeijianTheme.Background,
        topBar = {}
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WeijianTheme.Background)
                .padding(padding)
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PageHeader(
                title = document.title,
                onBack = { navController.popBackStackStable(Screen.ComplianceCenter.route) }
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = WeijianTheme.White,
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = document.body,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    color = WeijianTheme.PrimaryText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun ComplianceSummaryRow(document: ComplianceDocument, onClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(document.title, color = WeijianTheme.PrimaryText, fontWeight = FontWeight.SemiBold)
            Text(document.summary, color = WeijianTheme.SecondaryText, style = MaterialTheme.typography.bodySmall)
        }
        if (onClick != null) {
            Icon(Lucide.ChevronRight, contentDescription = stringResource(R.string.view), tint = WeijianTheme.TertiaryText)
        }
    }
}
