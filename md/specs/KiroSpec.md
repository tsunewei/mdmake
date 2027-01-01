schema_version: "1.1"

development_rules:
  rules_file: md/rules/rules.md
  rules_are_mandatory: true
  conflict_precedence: md/rules/rules.md
  conflict_handling:
    - 當本規格與 md/rules/rules.md 或其他規則衝突時，以 md/rules/rules.md 為準。
    - 不得自行套用較寬鬆的規則；發現衝突時停止變更並取得明確授權。
  rule_scope:
    - MVC 分層與職責
    - SOLID 設計原則
    - 命名規則
    - 檔案允許修改清單
    - Utility 共用與唯讀規則

project:
  name: mdmake
  description: 使用 Spring Boot 提供 Kiro 需求提交 API，並以靜態網頁建立需求與規格草稿
  version: 0.0.1-SNAPSHOT
  base_package: md.make

tech_stack:
  language: Java 27
  framework: Spring Boot 4.2.1
  build_tool: Maven
  api_style: REST
  data_format: JSON
  frontend:
    - HTML
    - Vanilla JavaScript
    - Tailwind CSS CDN
  ai_provider: not_configured
  database_support: not_configured

architecture:
  pattern: Spring Boot MVC + Static Web UI
  packages:
    md.make:
      - MdmakeApplication.java
    md.make.controller:
      - KiroSpecController.java
    md.make.dto:
      - KiroSpecRequestDto.java
    md.make.service:
      - KiroSpecService.java
      - KiroRequirementsStoreService.java
    md.make.component:
      - KiroRequirementsComponent.java
    md.make.utility:
      - GeneralUtility.java

configuration:
  default_server_port: 8080
  workspace_root_property: mdmake.workspace-root
  workspace_root: /Users/tsunewei/Documents/workspace-spring/micicd
  output_path: ${mdmake.workspace-root}/.kiro/specs/${featureSlug}/requirements.md
  current_ui_feature_slug: api
  secrets_policy: 目前沒有外部 API Key 或資料庫密碼設定。
  cors:
    origins: "*"

api:
  base_path: /api/kiro
  endpoints:
    - method: POST
      path: /submit
      purpose: 接收需求表單並將 requirements.md 寫入 Kiro spec 目錄。
      controller_method: submitKiroSpec
      request:
        content_type: application/json
        dto: md.make.dto.KiroSpecRequestDto
        fields:
          featureSlug:
            type: String
            required: true
            validation:
              - 不可為 null 或空白
              - 正規化後不可為空
              - 正規化後長度不可超過 100 個字元
              - 非英數、底線或連字號的字元會正規化為連字號
          title:
            type: String
            required: true
            validation:
              - 不可為 null 或空白
          description:
            type: String
            required: true
            validation:
              - 不可為 null 或空白
          acceptanceCriteria:
            type: List<String>
            required: true
            validation:
              - 不可為 null 或空集合
              - 每個條件不可為 null 或空白
      success:
        status_code: 201
        response_fields:
          status: created
          path: 實際 requirements.md 的絕對路徑
          nextStep: 提示使用者在 Kiro 中產生 design.md 與 tasks.md
      errors:
        400:
          - 必填欄位不完整
          - featureSlug 正規化後無效或超過 100 字元
        500:
          - 建立目錄或寫入 requirements.md 發生 I/O 錯誤
      frontend_payload_mapping:
        featureSlug: 固定傳送 api，並非由表單欄位輸入。
        title: 需求標題去除前後空白後傳送。
        description:
          source: buildDescription 將下列表單資訊合併為單一字串。
          included_fields:
            - 需求類型
            - 優先級
            - 目標模組或檔案路徑
            - 背景與要解決的問題
            - 技術範圍與平台
            - 非功能性需求
            - 驗收條件
        acceptanceCriteria: 去除前後空白並排除空白項目後傳送；若全部空白，會送出空集合並由後端回傳 400。

utility:
  specification: md/specs/GeneralUtility.md
  implementation: src/main/java/md/make/utility/GeneralUtility.java
  test: src/test/java/md/make/utility/GeneralUtilityTest.java
  public_methods:
    isNullOrBlank:
      input: String
      purpose: 判斷字串為 null 或僅含空白。
    isNullOrEmpty:
      input: Collection<?>
      purpose: 判斷集合為 null 或沒有元素。
    hasAnyNullOrBlank:
      input: Collection<String>
      purpose: 判斷集合為 null、空集合，或包含任一 null／空白字串。
  usage:
    - KiroSpecController.validateRequest 使用 GeneralUtility 組合請求欄位檢核。

static_resources:
  - file: src/main/resources/static/kiro.html
    access_path: /kiro.html
    purpose:
      - 提供 Kiro Spec Intake 需求工作台，透過 Vanilla JavaScript 管理表單狀態並即時更新預覽。
      - 編輯需求資料並以 POST /api/kiro/submit 儲存 requirements.md。
      - 預覽可複製或下載的 Kiro Prompt、API JSON Payload 與本地規格草稿。
    form:
      fields:
        requirement_type:
          required: true
          selection: 單選卡片
          options:
            feature: 新功能開發
            bugfix: Bug 修復
            refactor: 效能/架構重構
            api: API 串接
          default: feature
        title:
          required: true
          type: text
        priority:
          required: false
          options:
            P0: 緊急阻塞
            P1: 重要高優先
            P2: 一般排程
          default: P1
        module_path:
          required: false
          type: comma_separated_text
          usage: 描述目標模組或檔案路徑；未填時預覽會使用預設提示文字。
        scopes:
          required: false
          selection: 多選 chips
          options:
            - 前端 UI
            - 後端 API
            - 資料庫 Schema
            - 權限與驗證
            - 單元測試
            - CI/CD
          default:
            - 前端 UI
            - 後端 API
        nfrs:
          required: false
          selection: 多選核取方塊
          options:
            - 錯誤處理與重試
            - 響應式設計 (RWD)
            - 空狀態 / 載入狀態
            - 安全性檢查 (XSS/SQLi)
            - 多語系 / 時區
            - 維持向下相容
          default:
            - 錯誤處理與重試
            - 空狀態 / 載入狀態
        background:
          required: true
          type: textarea
        acceptance_criteria:
          required_by_ui: false
          type: editable_dynamic_list
          initial_item_count: 2
          behavior:
            - 可新增與移除條件；至少保留一列輸入欄位。
            - 空白條件不會放入 Prompt 或 API payload。
      presets:
        auth: 會員登入與角色權限控制範例，包含 JWT/Refresh Token 與角色權限需求。
        export: 後台報表非同步匯出 CSV 範例，包含 Excel 中文編碼及匯出狀態需求。
        bugfix: 付款回呼逾時與重複扣款修復範例，包含冪等、簽章驗證與非同步通知需求。
      validation:
        client_required_fields:
          - title 不可為空白。
          - background 不可為空白。
        behavior:
          - 欄位輸入時即更新 Prompt 與 JSON 預覽。
          - 驗證失敗時顯示欄位錯誤提示，不送出請求。
          - 送出期間停用送出按鈕並顯示載入狀態；API 失敗時顯示錯誤 Toast。
          - 重設會還原初始欄位值、預設選項、兩筆預設驗收條件及 Prompt 分頁。
    previews:
      tabs:
        prompt:
          content: 組裝供 Kiro Spec Mode 使用的 Markdown Prompt，包含基本資訊、背景、範圍、NFR、驗收條件與交付要求。
          actions:
            - 複製 Prompt
            - 依需求標題下載 Markdown
        spec:
          content: 顯示後端 requirements.md 儲存結果及瀏覽器端產生的規格草稿。
          local_draft_sections:
            - 需求摘要與影響範圍
            - User Story 與 Acceptance Criteria
            - design.md 技術設計要點
            - tasks.md 可勾選任務清單與完成進度
            - 建議補充的邊界案例
          task_generation:
            - 預設包含盤點模組及回歸驗證任務。
            - 資料庫 Schema 範圍會加入 Migration 任務。
            - 後端 API 或權限範圍會加入 API 實作任務。
            - 前端 UI 範圍會加入 UI 任務。
            - 單元測試範圍會加入測試任務。
            - CI/CD 範圍會加入 CI/CD 任務。
          actions:
            - 複製規格草稿
            - 下載規格草稿 Markdown
        api:
          content: 顯示目前表單對應的 JSON request payload。
          actions:
            - 複製 JSON Payload
      persistence_boundary:
        backend_generated: 只有 requirements.md 會寫入設定的 workspace root。
        browser_only: design.md、tasks.md 與完整規格草稿由前端組裝，不會寫入後端檔案。
    notes:
      - featureSlug 目前固定為 api；表單中的需求類型不會改變輸出目錄。
      - Request DTO 僅包含 featureSlug、title、description 與 acceptanceCriteria；其他欄位會合併至 description。
      - 前端驗證標題與背景；後端另驗證 slug、標題、description 及驗收條件。
      - 前端草稿僅在 API 成功後顯示，且不是後端產生或儲存的 design.md/tasks.md。

file_output:
  generated_file: requirements.md
  current_path: /Users/tsunewei/Documents/workspace-spring/micicd/.kiro/specs/api/requirements.md
  content_sections:
    - 需求標題
    - 需求說明
    - 驗收條件
  encoding: UTF-8
  overwrite_behavior: 同一個 featureSlug 再次送出時會覆寫既有 requirements.md。
  path_containment: 實際 spec 目錄不得脫離 workspaceRoot/.kiro/specs。

logging:
  - 目前沒有專用的請求或錯誤日誌設定。

testing:
  existing_coverage:
    - Spring Boot application context 載入測試
    - KiroSpecService slug 正規化與 Markdown 組裝測試
    - KiroRequirementsComponent UTF-8 寫檔與路徑穿越測試
    - GeneralUtility null、空白字串與集合檢核測試
  missing_coverage:
    - KiroSpecController POST endpoint 與 HTTP 201/400/500 測試
    - I/O 失敗回應測試
    - 完整端到端 HTML 與 Java API 測試

scope:
  in_scope:
    - GET /kiro.html 靜態需求工作台
    - POST /api/kiro/submit
    - Controller、DTO、Service、Store、Component 與 Utility 分層
    - 將 requirements.md 寫入設定的 workspace root
  not_implemented:
    - 呼叫 Kiro CLI 或 AI 模型
    - 後端產生 design.md 與 tasks.md
    - 使用者認證與授權
    - 資料庫儲存
    - 防止覆寫既有 requirements.md 的版本管理