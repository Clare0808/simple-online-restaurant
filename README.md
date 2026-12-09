# LeSavor 線上點餐系統

提供顧客瀏覽菜色、管理購物車、送出訂單及查詢訂單紀錄的餐廳網站
使用者可註冊與登入，登入後即可使用購物車與訂單功能

## Demo 連結

https://simple-online-restaurant.onrender.com

<img src="./src/assets/screenshot.png" width="600" />

## 功能介紹

- 使用者註冊、登入與登出
- 密碼以 BCrypt 雜湊後儲存
- Navbar 依登入狀態顯示購物車、使用者資訊或登入／註冊入口
- 瀏覽菜色與分類
- 將菜色加入購物車、調整數量及移除項目
- 選取購物車項目並確認送出訂單
- 查詢訂單紀錄與訂單明細
- 菜色資料由後端提供，支援 MongoDB 及本機菜色資料檔

## 使用技術

### 前端

- Vue 3
- Vue Router
- Pinia
- Axios

### 後端

- Java 17
- Spring Boot 3
- Spring Data MongoDB
- MongoDB
- JWT 登入憑證
- BCrypt 密碼雜湊

### 部署

- Docker
- Render

## 專案啟動方式

### 環境需求

- Node.js 與 npm
- Java 17
- Maven 3.9 或更新版本
- MongoDB（本機啟動後端時）

Windows 請設定 `JAVA_HOME` 指向 JDK 17 的安裝根目錄
例如 `C:\Program Files\Java\jdk-17`（路徑不要包含 `\bin`）
並在 `Path` 加入 `%JAVA_HOME%\bin`。設定後重新開啟 VS Code 或終端機，讓它讀取新的環境變數

可用以下指令確認：

```powershell
java -version
mvn -version
Test-Path "$env:JAVA_HOME\bin\java.exe"
```

最後一個指令應回傳 `True`


### 1. 安裝前端套件

在專案根目錄執行：

```bash
npm install
```

### 2. 設定後端環境變數

請在 `backend` 目錄建立 `.env`
內容可參考 `backend/.env.example`：

```env
MONGO_URL=mongodb://127.0.0.1:27017/simple_online_restaurant
JWT_SECRET=請設定至少32字元的隨機密鑰
PORT=3001
```

後端預設連接本機 MongoDB `127.0.0.1:27017`
資料庫名稱為 `simple_online_restaurant`

若已設定 `MONGO_URL`，則使用該連線 URI
請勿將正式環境的密鑰或資料庫密碼提交到 Git

### 3. 同時啟動前後端

若要同時啟動前端與後端，請在專案根目錄執行：

```bash
npm run start
```

此指令會透過 `concurrently` 同時執行 `npm run backend` 與 `npm run serve`

請在專案根目錄執行，並確認 Java、Maven 和 MongoDB 均可用

前端預設網址為 `http://localhost:8080`
後端預設監聽 `http://localhost:3001`

### 分別啟動前後端（選擇性）

前端：

```bash
npm run serve
```

Vue CLI 開發伺服器會顯示前端網址，通常是 `http://localhost:8080`

後端：

在另一個終端機視窗執行：

```bash
cd backend
mvn spring-boot:run
```

後端預設監聽 `http://localhost:3001`
