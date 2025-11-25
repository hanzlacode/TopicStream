# 🚀 TopicStream – Smart YouTube Category App with Offline Storage & Dashboard

**Android App for Categorized YouTube Learning**  
Kotlin • Jetpack Compose • Room • Hilt • Retrofit • Firebase • ONNX Runtime • Accompanist WebView

TopicStream is a structured YouTube learning app that organizes videos by **strict categories + subcategories**, stores them locally, and syncs periodically with Firebase.  
It includes a smart dashboard, history tracking, favorites, watch later, and local recommendations powered by ONNX.

---

## ✨ Features

### 🔹 Strict Category System
- Home feed with **category-based video lists**
- Subcategory support (e.g., Study → Math / Physics / Coding)
- Perfect for learning channels or education workflows

### 🔹 Smart Video Dashboard
- Daily watching summary  
- Time spent  
- Recently viewed  
- Recommended videos  

### 🔹 Full Local Playback
- Integrated YouTube player (`androidyoutubeplayer`)
- Video details screen
- Recommended videos displayed under the player

### 🔹 Advanced Search
- AI-enhanced search using ONNX embeddings
- Faster local matching with your stored videos
- Search filters by category / watch status

### 🔹 Watch Later & Favorites
- Save any video
- Watch later list
- Favorites list
- Smooth UI with Compose

### 🔹 Full App History
- Tracks all played videos  
- Intelligently avoids duplicates  
- Cleanly grouped history screen  

### 🔹 Scheduled Sync (Every 6 Hours)
- Auto-fetches new videos from Firebase
- Only updates when last sync ≥ 6 hours
- Reduces network load and Firestore cost

### 🔹 Offline-First Architecture
- Room stores:
  - Videos
  - Thumbnails
  - Categories
  - Watch history
  - ONNX embeddings
- Minimal API usage after first fetch

---

## 🛠 Tech Stack

### **Android & UI**
- Kotlin  
- Jetpack Compose  
- Material 3  
- Accompanist WebView  
- Navigation Compose  

### **Data Layer**
- Room Database  
- DataStore Preferences  
- Retrofit + Gson  

### **ML / Recommendations**
- ONNX Runtime (`onnxruntime-android`)  
- QInt8 ARM64 optimized model  
- Embedding-based video ranking

### **Backend**
- Firebase Firestore  
- Firebase Auth  (`soon`)
- Firebase Crashlytics  
- Firebase Analytics  

### **Architecture**
- MVVM  
- Hilt Dependency Injection  
- Repository pattern  
- Clean use-cases

---

## 📱 Screenshots

<img width="167"  alt="Screenshot 2025-11-25 202605" src="https://github.com/user-attachments/assets/f8a18568-2481-4216-b5ba-94533db617cf" />
<img width="167"  alt="Screenshot 2025-11-25 202237" src="https://github.com/user-attachments/assets/98b0564f-a262-4fec-a3fc-41ad8832db70" />
<img width="167"  alt="Screenshot 2025-11-25 202411" src="https://github.com/user-attachments/assets/e58fa659-0f68-46d7-9cef-d2b07d73632e" />
<img width="167" height="963" alt="Screenshot 2025-11-25 202655" src="https://github.com/user-attachments/assets/2ca23cfa-b3b6-40f7-ad33-47f049466868" />
<img width="167" height="963" alt="Screenshot 2025-11-25 202629" src="https://github.com/user-attachments/assets/25a2aeaa-7daf-42bb-b44f-5c5afa1f5601" />

---

## 📱 APK Download
- https://github.com/hanzlacode/TopicStream/releases/tag/v1.0.0
---

## 🔐 Permissions
- INTERNET  
- ACCESS_NETWORK_STATE  

---

## 🎯 Current Focus
- Expand recommendation engine  
- Improve offline search  
- Add more categories/subcategories  
- Add multi-language transcript support  

---

## 📫 Contact
**Author:** Md Hanzla Tanweer  
**Email:** hanzla.code@gmail.com
