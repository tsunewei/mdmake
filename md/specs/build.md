schema_version: "1.1"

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
  pattern: 現有實作為 Spring Boot Controller + Static Web UI
  new_development_pattern: Spring Boot MVC
  development_layers:
    controller: HTTP 路由、請求驗證、呼叫 Service 與整理 HTTP 回應；不承載交易流程或核心商業邏輯。
    service: 編排商業流程與交易邊界，協調 Component；不耦合 HTTP request/response 細節。
    component: 實作具體功能或外部系統介接，透過依賴注入供 Service 使用。
    utility: 提供跨功能共用、無狀態的輔助功能；新增前必須先確認沒有可重用的既有元件。
  packages:
    md.make:
      - MdmakeApplication.java
    md.make.controller:
      - KiroSpecController.java
      - KiroRequest record（定義於 KiroSpecController.java）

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
      purpose: 接收需求表單並將 requirements.md 寫入 Kiro spec 目錄
      request:
        content_type: application/json
        fields:
          featureSlug:
            type: String
            required: true
            validation:
              - 清理後不可為空
              - 長度不可超過 100 個字元
          title:
            type: String
            required: true
            validation:
              - 不可為空白
          description:
            type: String
            required: true
            validation:
              - 不可為空白
          acceptanceCriteria:
            type: List<String>
            required: true
            validation:
              - 不可為 null
              - 每個條件不可為 null 或空白
      success:
        status_code: 201
        response_fields:
          status: created
          path: 寫入檔案的絕對路徑
          nextStep: 提示使用者在 Kiro 中產生 design.md 與 tasks.md
      errors:
        400: 必填欄位不完整或 featureSlug 無效
        500: 建立目錄或寫入檔案時發生 I/O 錯誤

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
      - design.md 與 tasks.md 是前端產生的本地草稿，不是後端或 AI 產生的檔案

file_output:
  generated_file: requirements.md
  current_path: /Users/tsunewei/Documents/workspace-spring/micicd/.kiro/specs/api/requirements.md
  content_sections:
    - 需求標題
    - 需求說明
    - 驗收條件
  overwrite_behavior: 同一個 featureSlug 再次送出時會覆寫既有 requirements.md。

logging:
  - 目前沒有專用的請求或錯誤日誌設定。

testing:
  existing_coverage:
    - Spring Boot application context 載入測試。
  missing_coverage:
    - POST /api/kiro/submit 成功寫檔測試
    - 請求驗證錯誤測試
    - 檔案系統 I/O 失敗測試

change_policy:
  path_base: project_root
  rules_file: md/rules/rules.md
  rules_are_mandatory: true
  applies_to: Kiro 對應用程式原始碼與測試的變更
  allowlisted_paths:
    - src/main/**
    - src/test/**
  on_violation: 停止變更並要求明確授權
  utility_policy:
    existing_files: read_only
    new_file_allowed_only_after_reuse_check: true
    applies_to:
      - src/main/**/utility/**
      - src/main/**/util/**
      - src/test/**/utility/**
      - src/test/**/util/**
  excludes:
    - mdmake 產生的需求文件，例如 ${mdmake.workspace-root}/.kiro/specs/${featureSlug}/requirements.md

scope:
  in_scope:
    - GET /kiro.html 靜態需求工作台
    - POST /api/kiro/submit
    - 將 requirements.md 寫入設定的 workspace root
  not_implemented:
    - 呼叫 Kiro CLI 或 AI 模型
    - 後端產生 design.md 與 tasks.md
    - 使用者認證與授權
    - 資料庫儲存
    - 防止覆寫既有 requirements.md 的版本管理
