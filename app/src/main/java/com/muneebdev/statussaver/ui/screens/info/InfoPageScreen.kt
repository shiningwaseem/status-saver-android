package com.muneebdev.statussaver.ui.screens.info

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class InfoPageType(
    val key: String,
    val title: String
) {

    HOW_IT_WORKS(
        key = "how_it_works",
        title = "How It Works"
    ),

    FAQS(
        key = "faqs",
        title = "FAQs"
    ),

    ABOUT(
        key = "about",
        title = "About App"
    ),

    PRIVACY_TERMS(
        key = "privacy_terms",
        title = "Privacy & Terms"
    ),

    PERMISSIONS(
        key = "permissions",
        title = "Permissions"
    );

    fun createRoute(): String {

        return "info/$key"
    }

    companion object {

        const val PAGE_KEY_ARGUMENT =
            "pageKey"

        const val ROUTE =
            "info/{$PAGE_KEY_ARGUMENT}"

        fun fromKey(
            key: String?
        ): InfoPageType {

            return entries
                .firstOrNull { page ->

                    page.key == key
                }
                ?: HOW_IT_WORKS
        }
    }
}

private data class InfoSectionData(
    val title: String,
    val paragraphs: List<String> = emptyList(),
    val bullets: List<String> = emptyList()
)

@OptIn(
    ExperimentalMaterial3Api::class
)
@Composable
fun InfoPageRoute(
    pageType: InfoPageType,
    onBack: () -> Unit
) {

    InfoPageScreen(
        pageType = pageType,
        onBack = onBack
    )
}

@OptIn(
    ExperimentalMaterial3Api::class
)
@Composable
fun InfoPageScreen(
    pageType: InfoPageType,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val sections =
        when (
            pageType
        ) {

            InfoPageType.HOW_IT_WORKS ->
                howItWorksSections()

            InfoPageType.FAQS ->
                faqSections()

            InfoPageType.ABOUT ->
                aboutSections()

            InfoPageType.PRIVACY_TERMS ->
                privacyAndTermsSections()

            InfoPageType.PERMISSIONS ->
                permissionsSections()
        }

    Scaffold(
        modifier =
            modifier.fillMaxSize(),
        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = pageType.title,
                        fontWeight =
                            FontWeight.SemiBold
                    )
                },
                navigationIcon = {

                    IconButton(
                        onClick = onBack
                    ) {

                        Icon(
                            imageVector =
                                Icons.Rounded.ArrowBack,
                            contentDescription =
                                "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        innerPadding
                    ),
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 32.dp
                ),
            verticalArrangement =
                Arrangement.spacedBy(
                    12.dp
                )
        ) {

            item {

                PageIntro(
                    pageType = pageType
                )
            }

            items(
                items = sections,
                key = { section ->

                    section.title
                }
            ) { section ->

                InfoSectionCard(
                    section = section
                )
            }
        }
    }
}

@Composable
private fun PageIntro(
    pageType: InfoPageType
) {

    val description =
        when (
            pageType
        ) {

            InfoPageType.HOW_IT_WORKS ->
                "Learn how to connect WhatsApp or WhatsApp Business, browse and save statuses, use Stories, protect the app and store selected media inside Private Vault."

            InfoPageType.FAQS ->
                "Answers to common questions about statuses, Saved media, Favorites, notifications, App Lock, biometrics, Private Vault, sharing and privacy."

            InfoPageType.ABOUT ->
                "Information about Status Saver – Save & Share, its current features and its privacy-focused design."

            InfoPageType.PRIVACY_TERMS ->
                "Important information about local media access, encrypted Private Vault storage, temporary files, third-party services and your responsibilities when saving or sharing content."

            InfoPageType.PERMISSIONS ->
                "Status Saver uses a limited permission model designed around user-selected folders, optional notifications, device biometrics and Android scoped storage."
        }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 4.dp,
                    vertical = 6.dp
                )
    ) {

        Text(
            text = pageType.title,
            style =
                MaterialTheme
                    .typography
                    .headlineSmall,
            fontWeight =
                FontWeight.Bold
        )

        Spacer(
            modifier =
                Modifier.height(
                    6.dp
                )
        )

        Text(
            text = description,
            style =
                MaterialTheme
                    .typography
                    .bodyMedium,
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )
    }
}

@Composable
private fun InfoSectionCard(
    section: InfoSectionData
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surfaceContainer
            )
    ) {

        Column(
            modifier =
                Modifier.padding(
                    18.dp
                )
        ) {

            Text(
                text = section.title,
                style =
                    MaterialTheme
                        .typography
                        .titleMedium,
                fontWeight =
                    FontWeight.Bold
            )

            if (
                section.paragraphs.isNotEmpty() ||
                section.bullets.isNotEmpty()
            ) {

                Spacer(
                    modifier =
                        Modifier.height(
                            10.dp
                        )
                )
            }

            section
                .paragraphs
                .forEachIndexed { index, paragraph ->

                    Text(
                        text = paragraph,
                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium,
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )

                    if (
                        index <
                        section.paragraphs.lastIndex ||
                        section.bullets.isNotEmpty()
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(
                                    8.dp
                                )
                        )
                    }
                }

            section
                .bullets
                .forEach { bullet ->

                    Text(
                        modifier =
                            Modifier.padding(
                                bottom = 7.dp
                            ),
                        text = "• $bullet",
                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium,
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
                }
        }
    }
}

private fun howItWorksSections():
        List<InfoSectionData> {

    return listOf(

        InfoSectionData(
            title = "1. Choose a WhatsApp Source",
            paragraphs =
                listOf(
                    "On Home, choose WhatsApp or WA Business. Each source has its own separate folder connection and status list."
                )
        ),

        InfoSectionData(
            title = "2. Connect the .Statuses Folder",
            paragraphs =
                listOf(
                    "Tap Connect and Android's system folder picker opens near the expected status directory.",
                    "You must approve the folder yourself. Status Saver cannot silently give itself access to WhatsApp storage."
                ),
            bullets =
                listOf(
                    "WhatsApp and WhatsApp Business are connected separately.",
                    "Access is limited to the folder you approve through Android's Storage Access Framework.",
                    "The approved folder permission can be remembered by Android for future use.",
                    "You can disconnect a source later."
                )
        ),

        InfoSectionData(
            title = "3. Browse and Filter Statuses",
            paragraphs =
                listOf(
                    "After connection, available status photos and videos are displayed on Home."
                ),
            bullets =
                listOf(
                    "All shows photos and videos together.",
                    "Images shows only photos.",
                    "Videos shows only videos.",
                    "New shows statuses that have not yet been marked as seen inside Status Saver.",
                    "You can sort Newest First or Oldest First.",
                    "Refresh scans the authorized folder again."
                )
        ),

        InfoSectionData(
            title = "4. Stories Viewer",
            paragraphs =
                listOf(
                    "Tap a Home status to browse statuses in the full-screen Stories viewer.",
                    "Images can advance automatically and videos use the built-in video player. Video playback pauses when the app leaves the foreground."
                ),
            bullets =
                listOf(
                    "Viewed status tracking is kept locally by Status Saver.",
                    "The New filter uses this local seen/unseen information.",
                    "This does not mark or change anything inside WhatsApp itself."
                )
        ),

        InfoSectionData(
            title = "5. Save a Status",
            paragraphs =
                listOf(
                    "Tap the Download icon on a status card or use Save from the viewer.",
                    "Photos are normally saved under Pictures/Status Saver and videos under Movies/Status Saver using Android's public media system."
                ),
            bullets =
                listOf(
                    "Saving creates a separate copy.",
                    "The original WhatsApp status is not modified.",
                    "Saved copies appear in the Saved tab."
                )
        ),

        InfoSectionData(
            title = "6. Favorites",
            paragraphs =
                listOf(
                    "Use the heart control to bookmark a status inside Status Saver. Favorite items appear in the Favorites tab.",
                    "Favorite and Saved are separate states. A Favorite is not automatically copied to public media storage unless you also Save it."
                )
        ),

        InfoSectionData(
            title = "7. Share",
            paragraphs =
                listOf(
                    "Status Saver can open Android's normal share sheet or share directly to WhatsApp or WhatsApp Business when those apps are available.",
                    "Sharing an ordinary status uses the accessible media copy or URI. Private Vault sharing uses a separate secure temporary process described below."
                )
        ),

        InfoSectionData(
            title = "8. Multi-Select and Bulk Actions",
            paragraphs =
                listOf(
                    "Long-press supported media to enter selection mode, then select additional items or use Select All."
                ),
            bullets =
                listOf(
                    "Save multiple statuses.",
                    "Share multiple statuses where supported.",
                    "Add or remove Favorites.",
                    "Delete selected saved copies.",
                    "Manage multiple Private Vault items."
                )
        ),

        InfoSectionData(
            title = "9. App Lock",
            paragraphs =
                listOf(
                    "Settings > App Lock & Private Vault lets you create a 6-digit App Lock PIN.",
                    "The PIN itself is not stored as readable text. Status Saver stores a salted cryptographic hash used to verify the PIN."
                ),
            bullets =
                listOf(
                    "The app locks again when it leaves the foreground.",
                    "A correct PIN unlocks the app.",
                    "The PIN can be changed after verifying the current PIN.",
                    "Removing App Lock also disables biometric unlock."
                )
        ),

        InfoSectionData(
            title = "10. Fingerprint / Face Unlock",
            paragraphs =
                listOf(
                    "On supported Android devices you can enable biometric unlock after successfully authenticating with Android's biometric system.",
                    "Available biometric methods depend on your device, Android version and enrolled biometrics."
                ),
            bullets =
                listOf(
                    "Your 6-digit PIN remains available as a backup.",
                    "Biometric verification is handled by Android, not by Status Saver.",
                    "Status Saver does not receive your fingerprint image, face image or biometric template."
                )
        ),

        InfoSectionData(
            title = "11. Forgot PIN Recovery",
            paragraphs =
                listOf(
                    "If you forget the App Lock PIN, choose Forgot PIN and complete Android device authentication.",
                    "After successful device authentication, you can create a new 6-digit App Lock PIN."
                ),
            bullets =
                listOf(
                    "A secure Android screen lock must be configured on the device.",
                    "Cancelling or failing device authentication does not reset the App Lock PIN.",
                    "Resetting the App Lock PIN does not re-encrypt or erase existing Private Vault media."
                )
        ),

        InfoSectionData(
            title = "12. Private Vault",
            paragraphs =
                listOf(
                    "Private Vault lets you create an encrypted private copy of selected Saved photos or videos.",
                    "Vault media is encrypted using AES-256-GCM and a key maintained through Android Keystore."
                ),
            bullets =
                listOf(
                    "Vault files are stored in app-private storage rather than Pictures or Movies.",
                    "Adding to Vault does not automatically delete the original Saved or WhatsApp media.",
                    "Duplicate protection prevents the same tracked source from being repeatedly added.",
                    "Vault items can be selected and permanently deleted from encrypted storage."
                )
        ),

        InfoSectionData(
            title = "13. Secure Vault Preview",
            paragraphs =
                listOf(
                    "To preview an encrypted Vault item, Status Saver decrypts it into temporary app-private cache storage for viewing.",
                    "Images can be previewed and videos can be played without creating a permanent public gallery copy."
                ),
            bullets =
                listOf(
                    "The original Vault file remains encrypted.",
                    "Temporary preview files are cleaned when the preview is closed and by cache cleanup logic.",
                    "Private Vault and Vault preview screens use Android secure-window protection to block normal screenshots and many screen-recording captures."
                )
        ),

        InfoSectionData(
            title = "14. Secure Vault Sharing",
            paragraphs =
                listOf(
                    "When you share Vault media, Status Saver decrypts a temporary share copy into app-private cache and exposes only that temporary file through an Android FileProvider content URI.",
                    "The encrypted .ssv Vault file itself is not exposed to the receiving app."
                ),
            bullets =
                listOf(
                    "Normal Android Share is supported.",
                    "Direct WhatsApp sharing is supported when WhatsApp is installed.",
                    "Direct WA Business sharing is supported when WhatsApp Business is installed.",
                    "Temporary Vault share files are scheduled for cleanup and are not permanent gallery copies."
                )
        ),

        InfoSectionData(
            title = "15. Storage Manager",
            paragraphs =
                listOf(
                    "Manage Storage shows saved-media usage and temporary cache size and lets you manage large or unnecessary saved copies.",
                    "Automatic cache cleanup can also be configured from the Storage Manager."
                )
        ),

        InfoSectionData(
            title = "16. New Status Notifications",
            paragraphs =
                listOf(
                    "If notifications are enabled, Android can periodically run a background status check against folders you previously authorized.",
                    "When new status media is detected, Status Saver can show a notification."
                ),
            bullets =
                listOf(
                    "Checks are approximately every 15 minutes.",
                    "Android can delay background jobs for battery or system reasons.",
                    "This is not continuous real-time WhatsApp monitoring."
                )
        ),

        InfoSectionData(
            title = "17. Disconnecting a Source",
            paragraphs =
                listOf(
                    "Disconnect releases Status Saver's remembered access for that WhatsApp source.",
                    "Disconnecting does not automatically delete public Saved copies or encrypted Private Vault copies that you previously created."
                )
        )
    )
}

private fun faqSections():
        List<InfoSectionData> {

    return listOf(

        InfoSectionData(
            title = "Does Status Saver read my WhatsApp chats?",
            paragraphs =
                listOf(
                    "No. Status Saver does not read WhatsApp chat databases, private messages, contacts or account conversations."
                )
        ),

        InfoSectionData(
            title = "Why does the app need the .Statuses folder?",
            paragraphs =
                listOf(
                    "The folder contains the status media that Android makes available on the device. You choose the folder through Android's system folder picker."
                )
        ),

        InfoSectionData(
            title = "Does Status Saver have All Files Access?",
            paragraphs =
                listOf(
                    "No. The app does not request MANAGE_EXTERNAL_STORAGE / All Files Access. Status browsing is based on the specific folder that you authorize."
                )
        ),

        InfoSectionData(
            title = "Why are some statuses missing?",
            paragraphs =
                listOf(
                    "WhatsApp may only make status media available locally after it has been loaded or viewed in WhatsApp.",
                    "Open the status in WhatsApp, return to Status Saver and refresh the connected source."
                )
        ),

        InfoSectionData(
            title = "What does New mean?",
            paragraphs =
                listOf(
                    "The New filter represents status media that Status Saver has not yet recorded as seen.",
                    "This is local app tracking only and does not affect the viewed/read state inside WhatsApp."
                )
        ),

        InfoSectionData(
            title = "Can I use WhatsApp Business?",
            paragraphs =
                listOf(
                    "Yes. WhatsApp and WhatsApp Business are supported as separate sources with separate folder authorizations."
                )
        ),

        InfoSectionData(
            title = "Where are normal saved photos and videos stored?",
            paragraphs =
                listOf(
                    "Photos are normally saved under Pictures/Status Saver and videos under Movies/Status Saver so compatible gallery and media apps can find them."
                )
        ),

        InfoSectionData(
            title = "What is the difference between Saved, Favorite and Vault?",
            paragraphs =
                listOf(
                    "Saved means a separate public media copy has been created on your device.",
                    "Favorite is an in-app bookmark.",
                    "Private Vault is an additional encrypted app-private copy protected by the app's security layer."
                )
        ),

        InfoSectionData(
            title = "Does deleting from Vault delete the original?",
            paragraphs =
                listOf(
                    "No. Deleting a Private Vault item removes the encrypted Vault copy. It does not automatically delete the original WhatsApp status or separate Saved copy."
                )
        ),

        InfoSectionData(
            title = "How is Private Vault encrypted?",
            paragraphs =
                listOf(
                    "Vault media is encrypted using AES-256-GCM. The encryption key is maintained through Android Keystore rather than being stored as ordinary readable app data."
                )
        ),

        InfoSectionData(
            title = "Can I take screenshots inside Private Vault?",
            paragraphs =
                listOf(
                    "Private Vault and Vault preview screens request Android secure-window protection. On normal supported Android behavior this blocks screenshots and causes many screen-recording captures to appear blank or protected.",
                    "No application can guarantee protection against every external recording method, modified operating system or physical camera."
                )
        ),

        InfoSectionData(
            title = "Is Vault media decrypted permanently for preview?",
            paragraphs =
                listOf(
                    "No. The permanent Vault copy remains encrypted. A temporary decrypted preview file may be created inside the app's private cache and is cleaned when the preview is closed or by cache cleanup."
                )
        ),

        InfoSectionData(
            title = "What happens when I share Vault media?",
            paragraphs =
                listOf(
                    "A temporary decrypted share copy is created in app-private cache and shared using an Android FileProvider content URI.",
                    "The original encrypted Vault file is not directly exposed. Temporary share copies are scheduled for automatic cleanup and may remain in private cache for a limited period while another app reads them."
                )
        ),

        InfoSectionData(
            title = "What if I forget my App Lock PIN?",
            paragraphs =
                listOf(
                    "Tap Forgot PIN on the lock screen and complete Android device authentication. If verification succeeds, you can create a new App Lock PIN."
                )
        ),

        InfoSectionData(
            title = "Does resetting my PIN delete the Vault?",
            paragraphs =
                listOf(
                    "No. App Lock PIN verification and Vault encryption are separate. Resetting or changing the App Lock PIN does not intentionally re-encrypt or delete Vault media."
                )
        ),

        InfoSectionData(
            title = "Does Status Saver store my fingerprint or face?",
            paragraphs =
                listOf(
                    "No. Biometric verification is handled by Android's system biometric service. Status Saver only receives an authentication success, failure or error result."
                )
        ),

        InfoSectionData(
            title = "Why is biometric unlock not available on my phone?",
            paragraphs =
                listOf(
                    "Biometric unlock requires supported Android biometric hardware/software and an enrolled biometric. Current app biometric unlock requires Android 9 or newer."
                )
        ),

        InfoSectionData(
            title = "What happens if I uninstall the app or Clear App Data?",
            paragraphs =
                listOf(
                    "App-private data can be removed when Status Saver is uninstalled or when Android Clear Storage / Clear Data is used.",
                    "Private Vault encrypted files and the Android Keystore key required to decrypt them may therefore be permanently lost. Treat Private Vault as private local storage, not as a backup service."
                )
        ),

        InfoSectionData(
            title = "Does Clear Cache erase Private Vault?",
            paragraphs =
                listOf(
                    "The encrypted Private Vault itself is not stored in the normal cache directory and is not intentionally deleted by Clear Cache.",
                    "Temporary decrypted preview or share files stored in cache can be deleted, which is expected and does not remove the encrypted Vault copy."
                )
        ),

        InfoSectionData(
            title = "Why does Android 8 or 9 need storage permission?",
            paragraphs =
                listOf(
                    "Older Android versions can require legacy WRITE_EXTERNAL_STORAGE permission when saving public copies into Pictures or Movies.",
                    "The manifest limits that permission to Android 9 and older. Modern Android uses MediaStore instead."
                )
        ),

        InfoSectionData(
            title = "Why does the app request notification permission?",
            paragraphs =
                listOf(
                    "Android 13 and newer require POST_NOTIFICATIONS before an app can display ordinary notifications.",
                    "This permission is optional and is used for New Status notifications."
                )
        ),

        InfoSectionData(
            title = "Why does the app have biometric permission?",
            paragraphs =
                listOf(
                    "USE_BIOMETRIC allows Status Saver to ask Android to display the system biometric authentication prompt for optional App Lock unlocking.",
                    "It does not give Status Saver direct access to your fingerprint or face data."
                )
        ),

        InfoSectionData(
            title = "Can I still use my PIN after enabling biometrics?",
            paragraphs =
                listOf(
                    "Yes. The 6-digit PIN remains available as a fallback even when fingerprint or face unlock is enabled."
                )
        ),

        InfoSectionData(
            title = "Do New Status notifications run continuously?",
            paragraphs =
                listOf(
                    "No. Status Saver uses Android-scheduled background checks. Android decides the exact run time and may delay jobs to save battery."
                )
        )
    )
}

private fun aboutSections():
        List<InfoSectionData> {

    return listOf(

        InfoSectionData(
            title = "Status Saver – Save & Share",
            paragraphs =
                listOf(
                    "Status Saver is designed to help you browse media from WhatsApp status folders that you personally authorize, save selected photos and videos, organize Favorites, securely store selected media and share content using Android."
                )
        ),

        InfoSectionData(
            title = "Status Browsing",
            bullets =
                listOf(
                    "WhatsApp support.",
                    "WhatsApp Business support.",
                    "Separate source connections.",
                    "All, Images, Videos and New filters.",
                    "Newest First and Oldest First sorting.",
                    "Refresh and optional auto-refresh.",
                    "Local seen/unseen tracking.",
                    "Full-screen Stories viewer.",
                    "Image preview and video playback."
                )
        ),

        InfoSectionData(
            title = "Saving and Organizing",
            bullets =
                listOf(
                    "One-tap Save from status cards.",
                    "Saved media library.",
                    "Favorites.",
                    "Multi-select and Select All.",
                    "Bulk actions.",
                    "Delete saved copies with confirmation.",
                    "Storage Manager.",
                    "Cache size information and automatic cleanup options."
                )
        ),

        InfoSectionData(
            title = "Sharing",
            bullets =
                listOf(
                    "Android system share sheet.",
                    "Direct WhatsApp sharing.",
                    "Direct WhatsApp Business sharing.",
                    "Secure FileProvider-based sharing for decrypted Vault copies."
                )
        ),

        InfoSectionData(
            title = "Security",
            bullets =
                listOf(
                    "6-digit App Lock PIN.",
                    "Salted cryptographic PIN verification.",
                    "Optional fingerprint / face unlock on supported Android devices.",
                    "PIN fallback when biometrics are enabled.",
                    "Forgot PIN recovery through Android device authentication.",
                    "Private Vault encrypted with AES-256-GCM.",
                    "Vault key maintained through Android Keystore.",
                    "Screenshot and screen-capture protection on Private Vault screens.",
                    "Temporary private-cache decryption for Vault preview and sharing."
                )
        ),

        InfoSectionData(
            title = "Privacy-Focused Storage Access",
            paragraphs =
                listOf(
                    "Status Saver uses Android's Storage Access Framework for status folder access instead of unrestricted filesystem scanning.",
                    "The app is designed to work only with status folders that you explicitly authorize and does not require WhatsApp database access."
                )
        ),

        InfoSectionData(
            title = "Permissions Philosophy",
            paragraphs =
                listOf(
                    "The app avoids broad permissions that are unnecessary for its features. It does not request All Files Access, contacts, location, camera, microphone, SMS or Accessibility Service access for status saving."
                )
        ),

        InfoSectionData(
            title = "Local-First Design",
            paragraphs =
                listOf(
                    "Core status scanning, Saved/Favorite tracking, App Lock information and Private Vault storage are designed to operate locally on the device.",
                    "Status photos and videos do not need to be uploaded to an app-owned server for the core browse, save or Vault features."
                )
        ),

        InfoSectionData(
            title = "WhatsApp Trademark Notice",
            paragraphs =
                listOf(
                    "Status Saver is an independent application. It is not affiliated with, sponsored by, endorsed by or officially associated with WhatsApp LLC or Meta Platforms, Inc.",
                    "WhatsApp and related names, logos and trademarks belong to their respective owners."
                )
        ),

        InfoSectionData(
            title = "App Version",
            paragraphs =
                listOf(
                    "Version 1.0.0"
                )
        )
    )
}

private fun privacyAndTermsSections():
        List<InfoSectionData> {

    return listOf(

        InfoSectionData(
            title = "Privacy Policy",
            paragraphs =
                listOf(
                    "Last updated: August 2026.",
                    "Status Saver is designed to minimize unnecessary access to personal information and to process its core status-saving functionality locally on your device."
                )
        ),

        InfoSectionData(
            title = "Authorized Status Folder Access",
            paragraphs =
                listOf(
                    "Status Saver accesses WhatsApp or WhatsApp Business status media only after you choose a folder through Android's Storage Access Framework.",
                    "Android can persist this folder permission so the app can continue using the selected source until you disconnect it or the permission is otherwise removed."
                )
        ),

        InfoSectionData(
            title = "Media Information Processed Locally",
            bullets =
                listOf(
                    "Status media URI or local identifier.",
                    "File name.",
                    "Media type and MIME type.",
                    "File size.",
                    "Date or modification information available through Android.",
                    "Saved and Favorite state.",
                    "Local seen/unseen information used by the New filter."
                )
        ),

        InfoSectionData(
            title = "What We Do Not Intentionally Access",
            bullets =
                listOf(
                    "WhatsApp chat databases.",
                    "Private chat messages.",
                    "Phone contacts.",
                    "Precise or approximate location.",
                    "Camera recordings.",
                    "Microphone recordings.",
                    "SMS messages.",
                    "Accessibility Service data.",
                    "Unrestricted access to all files on the device."
                )
        ),

        InfoSectionData(
            title = "Saved Media",
            paragraphs =
                listOf(
                    "When you choose Save, Status Saver creates a separate media copy in Android public media storage.",
                    "Public Saved copies can therefore be visible to gallery, media, backup or other applications that have permission to access those files."
                )
        ),

        InfoSectionData(
            title = "Favorites and App Preferences",
            paragraphs =
                listOf(
                    "Favorites, theme, grid size, sorting, folder connections and related app state are stored locally as required for app functionality."
                )
        ),

        InfoSectionData(
            title = "App Lock PIN",
            paragraphs =
                listOf(
                    "The 6-digit App Lock PIN itself is not stored in readable plaintext.",
                    "Status Saver generates a random salt and stores a PBKDF2-based cryptographic hash used to verify PIN attempts."
                )
        ),

        InfoSectionData(
            title = "Biometric Authentication",
            paragraphs =
                listOf(
                    "When biometric unlock is enabled, authentication is performed by Android's biometric system.",
                    "Status Saver does not receive or store your fingerprint image, face image or biometric template. The app receives only the authentication result from Android."
                )
        ),

        InfoSectionData(
            title = "Forgot PIN Recovery",
            paragraphs =
                listOf(
                    "Forgot PIN recovery uses Android device authentication. A successful system authentication allows a new App Lock PIN to be created.",
                    "Status Saver does not know your Android device PIN, password or pattern."
                )
        ),

        InfoSectionData(
            title = "Private Vault Encryption",
            paragraphs =
                listOf(
                    "Private Vault media is stored as encrypted app-private data using AES-256-GCM.",
                    "The Vault encryption key is generated and maintained through Android Keystore and is separate from the 6-digit App Lock PIN."
                ),
            bullets =
                listOf(
                    "Changing the App Lock PIN does not intentionally re-encrypt Vault media.",
                    "Resetting the App Lock PIN does not intentionally erase Vault media.",
                    "Removing an item from Vault deletes its encrypted Vault copy."
                )
        ),

        InfoSectionData(
            title = "Temporary Vault Preview Files",
            paragraphs =
                listOf(
                    "Encrypted Vault media may be temporarily decrypted into the app's private cache when you preview it.",
                    "These temporary files are not intended to become permanent gallery copies and are cleaned when previews close or through cache-cleanup behavior."
                )
        ),

        InfoSectionData(
            title = "Temporary Vault Share Files",
            paragraphs =
                listOf(
                    "Sharing encrypted Vault media requires a temporary decrypted share copy in app-private cache.",
                    "Status Saver exposes only the temporary share file through a restricted Android FileProvider content URI. The encrypted Vault file itself is not exposed.",
                    "Temporary share files are scheduled for cleanup. A share copy can remain in private cache for a limited period, including while the receiving application reads it."
                )
        ),

        InfoSectionData(
            title = "Screenshot Protection",
            paragraphs =
                listOf(
                    "Private Vault and Vault preview screens use Android's secure-window flag to request screenshot and screen-capture protection.",
                    "This provides meaningful protection on normal Android devices but cannot guarantee protection against external cameras, compromised devices or every manufacturer-specific recording mechanism."
                )
        ),

        InfoSectionData(
            title = "Private Vault Is Not a Backup Service",
            paragraphs =
                listOf(
                    "Private Vault is local encrypted storage, not cloud backup.",
                    "Uninstalling Status Saver, clearing the app's storage/data, device failure or loss of required Android Keystore material can permanently make Vault media unavailable.",
                    "Keep another lawful backup of important media if permanent retention is required."
                )
        ),

        InfoSectionData(
            title = "Notifications and Background Checks",
            paragraphs =
                listOf(
                    "If enabled, Status Saver can use Android's job scheduler to periodically inspect previously authorized status folders for new media.",
                    "Background checks are approximately scheduled at 15-minute intervals, but Android controls actual timing and may delay execution."
                )
        ),

        InfoSectionData(
            title = "Internet and Network Access",
            paragraphs =
                listOf(
                    "The app includes internet and network-state permissions for online functionality such as Google Play services, advertising, billing, purchase verification, Play Store links or other network features included in a release.",
                    "Local status-folder scanning itself does not require your media to be uploaded to an app-owned server."
                )
        ),

        InfoSectionData(
            title = "Third-Party Services",
            paragraphs =
                listOf(
                    "A release may use third-party services such as Google Play services, advertising technology or Google Play Billing.",
                    "Those services may process app, device, advertising or purchase-related information according to their own policies and the configuration used by the installed release."
                )
        ),

        InfoSectionData(
            title = "Sharing With Other Apps",
            paragraphs =
                listOf(
                    "When you intentionally choose Share, media or a temporary media URI is provided to the application you select.",
                    "Once content is sent to another application, that receiving application's handling of the content is governed by its own functionality and privacy practices."
                )
        ),

        InfoSectionData(
            title = "Your Controls",
            bullets =
                listOf(
                    "Choose whether to authorize WhatsApp or WhatsApp Business folders.",
                    "Disconnect an authorized source.",
                    "Allow or deny notification permission.",
                    "Enable or disable biometric unlock.",
                    "Change or remove App Lock.",
                    "Choose which items to Save, Favorite, add to Vault, Share or delete.",
                    "Clear temporary app cache.",
                    "Manage Saved media using Storage Manager."
                )
        ),

        InfoSectionData(
            title = "Terms of Use",
            paragraphs =
                listOf(
                    "By using Status Saver, you agree to use the application lawfully, responsibly and only for content that you are permitted to access, store and share."
                )
        ),

        InfoSectionData(
            title = "Content Ownership",
            paragraphs =
                listOf(
                    "A status being visible on your device does not give you ownership of that content.",
                    "You remain responsible for obtaining any consent, licence or permission required before republishing, distributing, editing or commercially using another person's photo, video, artwork or other protected material."
                )
        ),

        InfoSectionData(
            title = "Privacy and Consent",
            paragraphs =
                listOf(
                    "Do not use Status Saver to violate another person's privacy or confidentiality.",
                    "You are responsible for considering whether saving or redistributing a status is appropriate and lawful in your jurisdiction."
                )
        ),

        InfoSectionData(
            title = "Acceptable Use",
            bullets =
                listOf(
                    "Do not use saved content for harassment, stalking or intimidation.",
                    "Do not impersonate another person.",
                    "Do not infringe copyright, trademark or other intellectual-property rights.",
                    "Do not use the application for unlawful activity.",
                    "Comply with the terms and policies of third-party platforms that you use."
                )
        ),

        InfoSectionData(
            title = "Private Vault Responsibility",
            paragraphs =
                listOf(
                    "You are responsible for remembering that Private Vault is device-local storage.",
                    "Status Saver cannot guarantee recovery of Vault media following uninstall, app-data deletion, device reset, device failure or loss of cryptographic key material."
                )
        ),

        InfoSectionData(
            title = "Security Limitations",
            paragraphs =
                listOf(
                    "App Lock, biometric authentication, encryption and screenshot protection reduce common privacy risks but no software security measure can guarantee absolute protection on every device or against a compromised operating system."
                )
        ),

        InfoSectionData(
            title = "No Affiliation With WhatsApp",
            paragraphs =
                listOf(
                    "Status Saver is not an official WhatsApp application and is not affiliated with, sponsored by or endorsed by WhatsApp LLC or Meta Platforms, Inc."
                )
        ),

        InfoSectionData(
            title = "Service Availability",
            paragraphs =
                listOf(
                    "Status access can depend on Android versions, device manufacturers, storage permissions and changes made by WhatsApp or WhatsApp Business to their storage structure.",
                    "Compatibility with every future version, device or status format cannot be guaranteed."
                )
        ),

        InfoSectionData(
            title = "Changes to Privacy Information and Terms",
            paragraphs =
                listOf(
                    "These notices may be updated when Status Saver features, third-party integrations or data-handling practices change.",
                    "You should review the version included with future releases when significant functionality is added."
                )
        )
    )
}

private fun permissionsSections():
        List<InfoSectionData> {

    return listOf(

        InfoSectionData(
            title = "Current Android Version",
            paragraphs =
                listOf(
                    "This device is running Android API ${Build.VERSION.SDK_INT}."
                )
        ),

        InfoSectionData(
            title = "Status Folder Access — Core Feature",
            paragraphs =
                listOf(
                    "Status Saver uses Android's Storage Access Framework rather than All Files Access.",
                    "When you tap Connect, Android displays its own folder picker and you choose the WhatsApp or WhatsApp Business .Statuses folder that Status Saver may read."
                ),
            bullets =
                listOf(
                    "Folder access is granted by you through Android.",
                    "WhatsApp and WhatsApp Business are authorized separately.",
                    "The app can persist the approved folder permission.",
                    "Disconnecting a source releases its stored folder access.",
                    "Status Saver does not use this permission to scan unrelated device folders."
                )
        ),

        InfoSectionData(
            title = "USE_BIOMETRIC — Optional Security Feature",
            paragraphs =
                listOf(
                    "Status Saver declares Android's biometric permission so it can display the Android system biometric prompt when fingerprint or face unlock is enabled.",
                    "Biometric unlock is optional and the 6-digit App Lock PIN remains available as a fallback."
                ),
            bullets =
                listOf(
                    "Authentication is performed by Android.",
                    "Status Saver does not receive your fingerprint image.",
                    "Status Saver does not receive your face image.",
                    "Status Saver does not receive or store your biometric template.",
                    "The exact biometric method available depends on your device and enrolled biometrics."
                )
        ),

        InfoSectionData(
            title = "Android Device Authentication — Forgot PIN",
            paragraphs =
                listOf(
                    "Forgot PIN recovery asks Android to verify the device owner using the phone's configured security.",
                    "After Android reports successful authentication, Status Saver allows creation of a new App Lock PIN."
                ),
            bullets =
                listOf(
                    "A secure phone screen lock must be configured.",
                    "Status Saver does not learn your device PIN, pattern or password.",
                    "Cancelling system authentication leaves the app locked."
                )
        ),

        InfoSectionData(
            title = "POST_NOTIFICATIONS — Android 13 and Newer",
            paragraphs =
                listOf(
                    "On Android 13 and newer, Status Saver requests notification permission before displaying New Status notifications."
                ),
            bullets =
                listOf(
                    "Notification permission is optional.",
                    "Denying it does not prevent normal status browsing, saving, Favorites, sharing, App Lock or Private Vault use.",
                    "Permission can be changed later in Android Settings.",
                    "Background checks are approximately every 15 minutes but Android can delay them."
                )
        ),

        InfoSectionData(
            title = "WRITE_EXTERNAL_STORAGE — Android 9 and Older",
            paragraphs =
                listOf(
                    "The app manifest limits legacy WRITE_EXTERNAL_STORAGE permission to Android 9 and older.",
                    "It is used only where older Android versions require legacy write access to create public Saved copies in Pictures or Movies."
                ),
            bullets =
                listOf(
                    "It is not requested for modern Android public-media saving.",
                    "Android 10 and newer use MediaStore.",
                    "It is separate from the SAF permission used to read your selected status folder."
                )
        ),

        InfoSectionData(
            title = "INTERNET",
            paragraphs =
                listOf(
                    "Internet permission supports network-based functionality included in a release, such as Google Play services, advertising, billing, purchase verification and external links.",
                    "Internet permission does not grant access to WhatsApp chats or databases."
                )
        ),

        InfoSectionData(
            title = "ACCESS_NETWORK_STATE",
            paragraphs =
                listOf(
                    "This permission lets the app or integrated online services determine whether network connectivity is available before attempting network operations."
                )
        ),

        InfoSectionData(
            title = "MediaStore — Modern Public Saving",
            paragraphs =
                listOf(
                    "On modern Android versions, Status Saver uses Android MediaStore to create Saved photo and video copies.",
                    "This avoids requesting broad legacy filesystem write access on newer Android versions."
                )
        ),

        InfoSectionData(
            title = "Android Keystore — Private Vault",
            paragraphs =
                listOf(
                    "Private Vault encryption uses an AES key maintained through Android Keystore.",
                    "This is an Android security facility rather than a runtime permission that you manually approve."
                ),
            bullets =
                listOf(
                    "The Vault encryption key is separate from the App Lock PIN.",
                    "The key is not intentionally stored as readable plaintext.",
                    "Loss of the app's Keystore material can make existing encrypted Vault files unrecoverable."
                )
        ),

        InfoSectionData(
            title = "FileProvider — Secure Vault Sharing",
            paragraphs =
                listOf(
                    "Private Vault sharing uses an internal Android FileProvider.",
                    "It creates a temporary content URI that grants another app read access only to a temporary decrypted share file."
                ),
            bullets =
                listOf(
                    "The encrypted Vault directory is not exposed.",
                    "The Vault preview cache is not exposed.",
                    "The provider is not exported for unrestricted access.",
                    "Temporary read access is granted only for the sharing operation."
                )
        ),

        InfoSectionData(
            title = "Secure Window Protection",
            paragraphs =
                listOf(
                    "Private Vault and Vault preview screens use Android FLAG_SECURE to request screenshot and screen-capture blocking.",
                    "FLAG_SECURE is not a user-granted permission. It is a window-security setting applied while protected screens are active."
                )
        ),

        InfoSectionData(
            title = "Background Status Checks",
            paragraphs =
                listOf(
                    "When notifications are available, Android's JobScheduler can periodically check status folders that you previously authorized.",
                    "Status Saver does not continuously watch WhatsApp in real time."
                ),
            bullets =
                listOf(
                    "Approximate scheduled interval: 15 minutes.",
                    "Android can delay checks for battery or system reasons.",
                    "No Accessibility Service is used.",
                    "Scanning remains limited to authorized status sources."
                )
        ),

        InfoSectionData(
            title = "Temporary Cache Access",
            paragraphs =
                listOf(
                    "Private Vault preview and sharing can create temporary decrypted files inside Status Saver's own private cache.",
                    "This does not require broad public-storage permission. Cache files are temporary and can be removed by the app's cleanup features or Android."
                )
        ),

        InfoSectionData(
            title = "Permissions Status Saver Does Not Request for Core Features",
            bullets =
                listOf(
                    "MANAGE_EXTERNAL_STORAGE / All Files Access.",
                    "Contacts permission.",
                    "Precise location.",
                    "Approximate location.",
                    "Camera permission.",
                    "Microphone permission.",
                    "SMS permission.",
                    "Phone-call permission.",
                    "Accessibility Service access.",
                    "WhatsApp database access.",
                    "Unrestricted filesystem scanning."
                )
        ),

        InfoSectionData(
            title = "Why This Permission Model Matters",
            paragraphs =
                listOf(
                    "The goal is to give Android and you control over sensitive access. You choose the status folders, Android handles biometric verification, modern public saving uses MediaStore, and encrypted Vault content remains in app-private storage."
                )
        )
    )
}