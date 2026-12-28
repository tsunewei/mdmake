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
      - 編輯需求標題、背景、技術範圍、非功能需求與驗收條件
      - 顯示 Kiro Prompt 與 JSON Payload 預覽
      - 以 POST /api/kiro/submit 送出需求
      - 顯示後端儲存路徑及本地規格草稿
    notes:
      - featureSlug 目前固定為 api
      - 前端產生的 design.md 與 tasks.md 草稿不是後端檔案產出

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