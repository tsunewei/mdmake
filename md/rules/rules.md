# 原始碼檔案變更規則

## 適用範圍
本規則限制 Kiro 根據規格進行的應用程式原始碼變更。

## MVC 分層與職責
- **Controller**：負責 HTTP 路由、請求接收與驗證、呼叫 Service，以及整理 HTTP 回應；不得放置交易流程或核心商業邏輯。
- **Service**：負責商業流程編排與交易邊界，協調 Component；不得耦合 HTTP request/response 細節。
- **Component**：負責具體功能實作或外部系統介接，透過依賴注入供 Service 使用；不得將多個層級的職責混在一起。
- **Utility**：只放置跨功能共用、無狀態且可重用的輔助功能，不放置特定業務流程或交易邏輯。

## 命名規則
- Java 類別、介面、record 與 enum 使用 PascalCase；名稱應以功能或領域名稱加上職責類型後綴，概略說明其用途，例如 `ApiCallController`、`KiroSpecService`、`KiroRequirementsComponent`。
- Controller 類別使用「功能＋Controller」，例如 `KiroSpecController`；檔名與 public 類別名稱一致。
- Component 類別使用「功能＋Component」，例如 `KiroRequirementsComponent`；若實作特定介面，也可依功能使用更精確的職責後綴，但仍不得只使用無意義名稱。
- Service 類別使用「功能＋Service」，例如 `KiroSpecService`；檔名與 public 類別名稱一致。
- DTO 類別或 record 名稱統一以 `Dto` 結尾；若需要區分請求與回應，使用「功能＋Request/Response＋Dto」，例如 `KiroSpecRequestDto`、`KiroSpecResponseDto`；若不需區分方向，使用「功能＋Dto」，例如 `KiroSpecDto`。
- Java 檔名必須與其中的 public 類別、介面、record 或 enum 名稱一致，例如 `ApiCallController.java`。
- 方法／函式名稱使用 lowerCamelCase，並以清楚的動作或意圖命名，例如 `submitKiroSpec()`、`writeRequirements()`；不得使用 `dunction` 等錯誤拼字或含糊名稱。
- 欄位、區域變數與參數使用 lowerCamelCase，名稱需表達其用途。
- 測試方法名稱應說明被測行為與預期結果，避免使用 `test1()` 等無法辨識意圖的名稱。
- Java 介面使用「功能＋介面職責後綴」，例如 `KiroRequirementsStoreService`、`ApiCallGateway`、`UserAuthenticationProvider`；介面名稱需概略表達功能與抽象職責，不得只使用泛用或無意義名稱。
- 功能型 Service 抽象介面使用「功能＋StoreService」，例如 `KiroRequirementsStoreService`；這類介面定義可替換的外部 I/O 或儲存行為，供對應 Service 依賴反轉使用。
- Repository 類型介面使用「功能＋Repository」，Gateway 類型介面使用「功能＋Gateway」。

## SOLID 設計原則
所有新增或修改的應用程式元件（Controller、Service、Component 與 Utility）都必須遵循 SOLID；實作前應檢查設計，測試時應涵蓋其公開行為：
- **S — Single Responsibility Principle（單一職責）**：每個類別或模組只負責一個明確職責，避免混合 HTTP、商業流程、I/O 與格式轉換。
- **O — Open/Closed Principle（開放封閉）**：新增行為優先透過擴充或替換抽象實作完成，避免不必要地修改穩定且無關的既有元件。
- **L — Liskov Substitution Principle（里氏替換）**：實作或子型別必須遵守其抽象契約，能替換抽象而不破壞呼叫端預期。
- **I — Interface Segregation Principle（介面隔離）**：介面應小而聚焦，呼叫端不應被迫依賴不使用的方法。
- **D — Dependency Inversion Principle（依賴反轉）**：高階商業流程依賴抽象而非具體細節；需要替換或隔離的外部 I/O、時間或服務，應透過介面或注入邊界管理。
- 不得為了形式符合 SOLID 而引入沒有實際替換需求的多餘介面、抽象層或類別；設計應保持簡單並符合本專案規模。

## 允許變更的路徑
所有路徑皆相對於專案根目錄。一般程式碼只允許在以下路徑新增、修改或刪除：

- `src/main/**`
- `src/test/**`

## Utility 共用元件規則
- 新增 Utility 前，必須先搜尋並檢查 `src/main/` 與 `src/test/` 中既有的共用元件及其使用方式。
- 只有確認沒有可重用元件能滿足需求時，才可新增 Utility；新增時需保持單一職責、無狀態，並為其補上適當測試。
- `src/main/**/utility/**`、`src/test/**/utility/**`（以及名稱為 `util` 的同義目錄）內既有檔案視為唯讀：不得修改、刪除或重新命名。
- 若既有 Utility 有缺陷或需求必須修改它，應停止變更並先取得明確授權；不得以複製既有程式碼建立替代版本來規避此限制。

## 禁止事項
- 不得新增、修改或刪除上述允許路徑以外的應用程式原始碼或測試檔案。
- 可以新增測試案例，但不得修改或刪除任何既有測試案例；`src/test/**` 中既有的測試案例均視為唯讀。
- 每次完成程式碼變更後，必須執行專案完整測試套件，並確認所有測試案例通過，才可視為完成；回歸測試失敗時，必須明確顯示失敗的測試案例及錯誤原因（包含相關錯誤訊息），不得只回報測試失敗；若測試未通過或無法執行，不得宣稱變更已完成，並須回報結果。
- Utility 唯讀規則優先於一般 `src/main/**` 允許清單；允許新增符合前述條件的新 Utility 檔案，但不允許變更既有 Utility 檔案。
- 若需求必須變更允許路徑以外的檔案，應停止變更並先取得明確授權。
- 不得以重新命名、符號連結或其他方式繞過路徑限制。

## 文件優先順序與衝突處理
- `md/rules/rules.md` 是開發規則的最高優先來源。
- 當 `md/specs/KiroSpec.md`、其他規格文件或程式註解與本規則衝突時，以 `md/rules/rules.md` 為準。
- 發現規則衝突時不得自行選擇較寬鬆的規則；應停止變更、記錄衝突內容並取得明確授權。

## 規則文件
`md/rules/rules.md` 與 `md/specs/KiroSpec.md` 是規格及規則文件，不屬於 Kiro 產生的應用程式原始碼變更。