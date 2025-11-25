//package com.brogaming.topicstream.ui.screens
//
//import android.annotation.SuppressLint
//import android.util.Log
//import android.webkit.JavascriptInterface
//import android.webkit.WebChromeClient
//import android.webkit.WebView
//import android.webkit.WebViewClient
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.viewinterop.AndroidView
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import androidx.navigation.NavHostController
//import com.brogaming.topicstream.data.model.Video
//import com.brogaming.topicstream.data.repository.UserDataRepository
//import com.brogaming.topicstream.data.repository.VideoRepository
//import dagger.hilt.android.lifecycle.HiltViewModel
//import kotlinx.coroutines.launch
//import org.json.JSONObject
//import javax.inject.Inject
//
//@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
//@Composable
//fun SettingsScreen(navController: NavHostController) {
//    val viewModel: VideoWebViewModel = hiltViewModel()
//    var showDialog by remember { mutableStateOf(false) }
//
//    Scaffold(
//        floatingActionButton = {
//            FloatingActionButton(onClick = { showDialog = true }) {
//                Text("Add")
//            }
//        }
//    ) { padding ->
//// Column(
//// modifier = Modifier
//// .fillMaxSize()
//// .padding(padding)
//// ) {
//        AndroidView(
//            modifier = Modifier
//// .weight(1f)
//                .fillMaxWidth(),
//            factory = { context ->
//                WebView(context).apply {
//                    settings.javaScriptEnabled = true
//                    webViewClient = WebViewClient()
//                    webChromeClient = WebChromeClient()
//                    addJavascriptInterface(viewModel.bridge, "AndroidBridge")
//                    loadUrl("https://m.youtube.com")
//                }
//            },
//            update = { view -> viewModel.setWebView(view) }
//        )
//
//        Divider()
//
//        Text(
//            text = "Saved videos (${viewModel.videos.size})",
//            style = MaterialTheme.typography.titleMedium,
//            modifier = Modifier.padding(8.dp)
//        )
//
//// LazyColumn(
//// modifier = Modifier
//// .fillMaxWidth()
//// .weight(1f)
//// ) {
//// items(viewModel.videos) { video ->
//// Column(Modifier.padding(8.dp)) {
//// Text(video.title, style = MaterialTheme.typography.bodyLarge)
//// Text(video.videoId, style = MaterialTheme.typography.bodySmall)
//// Divider()
//// }
//// }
//// }
//    }
//
//    if (showDialog) {
//        CategoryDialog(
//            onDismiss = { showDialog = false },
//            onConfirm = { category, keywords ->
//                showDialog = false
//                viewModel.extractAndSaveVideoWithMeta(category, keywords)
//            }
//        )
//    }
//// }
//}
//
//@Composable
//fun CategoryDialog(
//    onDismiss: () -> Unit,
//    onConfirm: (String, List<String>) -> Unit
//) {
//    var category by remember { mutableStateOf("Youtube") }
//    var keywordsText by remember { mutableStateOf("") }
//
//    AlertDialog(
//        onDismissRequest = onDismiss,
//        title = { Text("Add Video Details") },
//        text = {
//            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
//                OutlinedTextField(
//                    value = category,
//                    onValueChange = { category = it },
//                    label = { Text("Category") },
//                    singleLine = true
//                )
//                OutlinedTextField(
//                    value = keywordsText,
//                    onValueChange = { keywordsText = it },
//                    label = { Text("Keywords (comma separated)") },
//                    placeholder = { Text("study, coding, motivation") }
//                )
//            }
//        },
//        confirmButton = {
//            TextButton(onClick = {
//                val list = keywordsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
//                onConfirm(category.ifEmpty { "General" }, list)
//            }) {
//                Text("Save")
//            }
//        },
//        dismissButton = {
//            TextButton(onClick = onDismiss) {
//                Text("Cancel")
//            }
//        }
//    )
//}
//
//
//
//@HiltViewModel
//class VideoWebViewModel @Inject constructor(
//    private val repository: VideoRepository,
//    private val userRepository: UserDataRepository
//) : ViewModel() {
//
//    private var webView: WebView? = null
//    var videos by mutableStateOf<List<Video>>(emptyList())
//        private set
//
//    init {
//        loadAllVideos()
//    }
//
//    val bridge = object {
//        @JavascriptInterface
//        fun onVideoJsonReceived(json: String) {
//            viewModelScope.launch {
//                try {
//                    Log.d("VideoExtract", "✅ Full JSON received: $json")
//                    val obj = JSONObject(json)
//
//                    val video = Video(
//                        videoId = obj.optString("videoId"),
//                        title = obj.optString("title", "Unknown Title"),
//                        description = obj.optString("description"),
//                        thumbnailUrl = obj.optString("thumbnailUrl"),
//                        category = obj.optString("category", "YouTube"),
//                        tags = parseHashtags(obj.optJSONArray("hashtags")),
//                        channelName = obj.optString("channelName", "Unknown Channel"),
//                        uploadDate = obj.optString("uploadDate"),
//                        submittedBy = "WebExtract",
//                        createdAt = System.currentTimeMillis()
//                    )
//
//                    repository.insertVideo(video)
//                    Log.d("VideoExtract", "✅ Video saved: Title='${video.title}', Channel='${video.channelName}', Views='${obj.optString("viewCount")}'")
//                    loadAllVideos()
//
//                } catch (e: Exception) {
//                    Log.e("VideoExtract", "❌ Error parsing video data", e)
//                }
//            }
//        }
//
//        @JavascriptInterface
//        fun onDebugLog(message: String) {
//            Log.d("JSExtract", message)
//        }
//    }
//
//
//    fun extractAndSaveVideoWithMeta(category: String, keywords: List<String>) {
//        val jsCode = """
//(function() {
//const log = (msg) => {
//console.log(msg);
//if (window.AndroidBridge && window.AndroidBridge.onDebugLog) {
//window.AndroidBridge.onDebugLog(msg);
//}
//};
//
//function extractYouTubeData() {
//log("🔍 Starting extraction on: " + window.location.href);
//const result = {};
//const isMobile = window.location.hostname.includes('m.youtube.com');
//log("📱 Mobile detected: " + isMobile);
//
//try {
//// 1. Extract Video ID - Universal method
//log("📹 Extracting Video ID...");
//const urlMatch = window.location.href.match(/[?&]v=([^&]+)/);
//const videoIdAttr = document.querySelector('[video-id]')?.getAttribute('video-id');
//result.videoId = urlMatch?.[1] || videoIdAttr || '';
//log("📹 Video ID: '" + result.videoId + "'");
//
//// 2. Extract Title - Mobile + Desktop selectors
//log("📝 Extracting Title...");
//const titleSelectors = isMobile ? [
//'.page-header-view-model-wiz__page-header-headline h1',
//'.media-item-headline',
//'.slim-video-metadata-title',
//'h1[class*="title"]',
//'meta[property="og:title"]'
//] : [
//'ytd-watch-metadata h1 yt-formatted-string',
//'h1.ytd-watch-metadata',
//'#title h1 yt-formatted-string',
//'meta[property="og:title"]'
//];
//
//for (const selector of titleSelectors) {
//const element = document.querySelector(selector);
//if (element) {
//result.title = selector.includes('meta') ?
//element.content :
//element.textContent?.trim();
//if (result.title && result.title.length > 0) {
//log("📝 Title found with selector: " + selector);
//break;
//}
//}
//}
//log("📝 Title: '" + (result.title || 'NOT FOUND') + "'");
//
//// 3. Extract Channel Name - Mobile + Desktop
//log("👤 Extracting Channel...");
//const channelSelectors = isMobile ? [
//'.page-header-view-model-wiz__page-header-metadata a',
//'.media-channel a',
//'.slim-owner-view-model a',
//'a[href*="/@"]',
//'a[href*="/channel/"]',
//'a[href*="/c/"]'
//] : [
//'ytd-channel-name a',
//'#owner ytd-channel-name a',
//'yt-formatted-string[href*="/@"]',
//'#upload-info ytd-channel-name a'
//];
//
//for (const selector of channelSelectors) {
//const element = document.querySelector(selector);
//if (element?.textContent?.trim()) {
//result.channelName = element.textContent.trim();
//result.channelUrl = element.href || '';
//log("👤 Channel found with selector: " + selector);
//break;
//}
//}
//log("👤 Channel: '" + (result.channelName || 'NOT FOUND') + "'");
//
//// 4. Extract Views & Date - Universal approach
//log("📊 Extracting Views & Date...");
//const infoSelectors = isMobile ? [
//'.media-item-metadata',
//'.slim-video-metadata-details',
//'.page-header-view-model-wiz__page-header-metadata',
//'.metadata-line'
//] : [
//'#info yt-formatted-string',
//'ytd-watch-info-text #info',
//'#view-count',
//'#date-text'
//];
//
//let infoText = '';
//for (const selector of infoSelectors) {
//const elements = document.querySelectorAll(selector);
//elements.forEach(el => {
//if (el.textContent) {
//infoText += el.textContent + ' ';
//}
//});
//}
//
//// Also check meta tags
//const metaDesc = document.querySelector('meta[name="description"]')?.content || '';
//infoText += ' ' + metaDesc;
//
//log("📊 Info text found: '" + infoText.substring(0, 150) + "...'");
//
//// Parse views - Enhanced patterns
//const viewPatterns = [
///([\d,]+)\s*views?/i,
///([\d.]+[KMB]?)\s*views?/i,
///([\d,]+)\s*조회수/i,
///([\d,]+)\s*просмотров/i,
///([\d,]+)\s*vues/i
//];
//
//for (const pattern of viewPatterns) {
//const match = infoText.match(pattern);
//if (match) {
//result.viewCount = match[1];
//log("📊 Views found: " + result.viewCount);
//break;
//}
//}
//
//// Parse date - Enhanced patterns
//const datePatterns = [
///(\d{1,2}\s+\w{3,9}\s+\d{4})/i,
///(\d{1,2}\/\d{1,2}\/\d{4})/,
///(\d{4}-\d{2}-\d{2})/,
///(\d+\s+(?:days?|weeks?|months?|years?|días?|semaines?|mois|années?)\s+ago)/i,
///(hace\s+\d+\s+(?:días?|semanas?|meses?|años?))/i
//];
//
//for (const pattern of datePatterns) {
//const match = infoText.match(pattern);
//if (match) {
//result.uploadDate = match[1];
//log("📊 Date found: " + result.uploadDate);
//break;
//}
//}
//
//// 5. Extract Description - Mobile + Desktop
//log("📄 Extracting Description...");
//const descSelectors = isMobile ? [
//'.media-item-description',
//'.structured-description-content',
//'.expandable-metadata',
//'meta[property="og:description"]',
//'meta[name="description"]'
//] : [
//'ytd-text-inline-expander yt-attributed-string',
//'#description-text yt-attributed-string',
//'ytd-text-inline-expander #expanded yt-attributed-string',
//'meta[property="og:description"]'
//];
//
//for (const selector of descSelectors) {
//const element = document.querySelector(selector);
//if (element) {
//const text = selector.includes('meta') ?
//element.content :
//element.textContent?.trim();
//if (text && text.length > 20) {
//result.description = text;
//log("📄 Description found with selector: " + selector);
//break;
//}
//}
//}
//log("📄 Description length: " + (result.description?.length || 0));
//
//// 6. Extract Hashtags - Universal
//log("🏷️ Extracting Hashtags...");
//const hashtagSelectors = [
//'a[href*="/hashtag/"]',
//'a[href*="#"]',
//'[href*="hashtag"]'
//];
//
//result.hashtags = [];
//for (const selector of hashtagSelectors) {
//const elements = document.querySelectorAll(selector);
//elements.forEach(el => {
//const text = el.textContent?.trim();
//if (text && (text.startsWith('#') || el.href.includes('hashtag'))) {
//const hashtag = text.startsWith('#') ? text : '#' + text;
//if (!result.hashtags.includes(hashtag)) {
//result.hashtags.push(hashtag);
//}
//}
//});
//}
//log("🏷️ Hashtags found: " + result.hashtags.length);
//
//// 7. Extract Like Count - Universal
//log("👍 Extracting Like Count...");
//const likeSelectors = [
//'button[aria-label*="like"] .yt-spec-button-shape-next__button-text-content',
//'[role="button"][aria-pressed] .yt-spec-button-shape-next__button-text-content',
//'.segmented-like-dislike-button-view-model button:first-child .yt-spec-button-shape-next__button-text-content',
//'.icon-like + .count, .like-count'
//];
//
//for (const selector of likeSelectors) {
//const element = document.querySelector(selector);
//if (element?.textContent?.trim() && /\d/.test(element.textContent)) {
//result.likeCount = element.textContent.trim();
//log("👍 Likes found: " + result.likeCount);
//break;
//}
//}
//
//// 8. Try ytInitialData for missing info (Universal fallback)
//if (!result.title || !result.channelName) {
//log("🔄 Trying ytInitialData fallback...");
//try {
//if (window.ytInitialData) {
//const videoDetails = window.ytInitialData?.contents?.twoColumnWatchNextResults?.results?.results?.contents?.[0]?.videoPrimaryInfoRenderer;
//const ownerDetails = window.ytInitialData?.contents?.twoColumnWatchNextResults?.results?.results?.contents?.[1]?.videoSecondaryInfoRenderer?.owner?.videoOwnerRenderer;
//
//if (videoDetails && !result.title) {
//result.title = videoDetails.title?.runs?.[0]?.text || videoDetails.title?.simpleText || '';
//log("🔄 Title from ytInitialData: " + result.title);
//}
//
//if (ownerDetails && !result.channelName) {
//result.channelName = ownerDetails.title?.runs?.[0]?.text || '';
//log("🔄 Channel from ytInitialData: " + result.channelName);
//}
//}
//} catch (e) {
//log("⚠️ ytInitialData parsing failed: " + e.message);
//}
//}
//
//// Generate thumbnails
//if (result.videoId) {
//result.thumbnailUrl = `https://img.youtube.com/vi/${'$'}{result.videoId}/maxresdefault.jpg`;
//result.thumbnailMedium = `https://img.youtube.com/vi/${'$'}{result.videoId}/mqdefault.jpg`;
//}
//
//// Add metadata
//result.category = "${category}";
//result.customKeywords = "${keywords.joinToString(",")}";
//result.extractedAt = new Date().toISOString();
//result.pageUrl = window.location.href;
//result.isMobile = isMobile;
//
//log("✅ Extraction summary:");
//log(" - Video ID: '" + result.videoId + "'");
//log(" - Title: '" + (result.title?.substring(0, 50) || 'MISSING') + "...'");
//log(" - Channel: '" + (result.channelName || 'MISSING') + "'");
//log(" - Views: '" + (result.viewCount || 'MISSING') + "'");
//log(" - Date: '" + (result.uploadDate || 'MISSING') + "'");
//
//return result;
//
//} catch (error) {
//log("❌ Extraction error: " + error.message);
//log("❌ Stack: " + error.stack);
//return null;
//}
//}
//
//// Wait for page to be ready, then extract
//function waitAndExtract() {
//let attempts = 0;
//const maxAttempts = 10;
//
//const tryExtract = () => {
//attempts++;
//log(`🕒 Extraction attempt ${'$'}{attempts}/${'$'}{maxAttempts}`);
//
//const data = extractYouTubeData();
//
//// Check if we got meaningful data
//const hasData = data && (data.title || data.channelName || data.viewCount);
//
//if (hasData && window.AndroidBridge) {
//window.AndroidBridge.onVideoJsonReceived(JSON.stringify(data));
//log("📤 Data sent to Android successfully!");
//return;
//}
//
//if (attempts < maxAttempts) {
//log(`⏳ Retrying in 2 seconds... (attempt ${'$'}{attempts + 1})`);
//setTimeout(tryExtract, 2000);
//} else {
//log("❌ Max attempts reached. Sending partial data...");
//if (data && window.AndroidBridge) {
//window.AndroidBridge.onVideoJsonReceived(JSON.stringify(data));
//}
//}
//};
//
//tryExtract();
//}
//
//// Start extraction with delay for page load
//if (document.readyState === 'loading') {
//document.addEventListener('DOMContentLoaded', waitAndExtract);
//} else {
//setTimeout(waitAndExtract, 1000);
//}
//
//})();
//""".trimIndent()
//
//        Log.d("VideoExtract", "🚀 Executing enhanced mobile+desktop extraction...")
//        webView?.evaluateJavascript(jsCode, null)
//    }
//
//    private fun parseHashtags(jsonArray: org.json.JSONArray?): List<String> {
//        if (jsonArray == null) return emptyList()
//        return (0 until jsonArray.length()).map { jsonArray.getString(it) }
//    }
//
//    private fun loadAllVideos() {
//        viewModelScope.launch {
//            val category = userRepository.getUser().get(0).category
//            videos = repository.getAllVideos(category)
//        }
//    }
//
//    fun setWebView(webView: WebView) {
//        this.webView = webView
//        setupWebViewClient()
//    }
//
//    private fun setupWebViewClient() {
//        webView?.webViewClient = object : WebViewClient() {
//            override fun onPageFinished(view: WebView?, url: String?) {
//                super.onPageFinished(view, url)
//                if (url?.contains("watch?v=") == true) {
//                    Log.d("VideoExtract", "✅ YouTube video page loaded: $url")
//                }
//            }
//        }
//    }
//}
//
//
//fun extractKeywords(title: String, description: String): List<String> {
//    val text = (title + " " + description)
//        .lowercase()
//        .replace(Regex("[^a-z0-9 ]"), " ")
//
//    val commonWords = setOf(
//        "the","and","for","you","your","how","this","that","with","from",
//        "what","when","where","can","are","was","will","just","need","make","create"
//    )
//
//    return text.split(" ")
//        .filter { it.length > 3 && it !in commonWords }
//        .groupingBy { it }
//        .eachCount()
//        .entries
//        .sortedByDescending { it.value }
//        .take(8)
//        .map { it.key }
//}
//
