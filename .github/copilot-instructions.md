# GitHub Copilot Instructions

<!-- 在此处填写你希望 AI 每次都遵守的项目规范，例如： -->

## 代码规范

- 所有字段和变量如果非可变则使用 `final` 修饰
- 使用 Lombok 简化代码，避免冗余的 getter/setter/构造函数等
- 使用 `@RequiredArgsConstructor` 进行依赖注入
- this. 访问成员变量，避免与局部变量混淆
- 方法命名使用驼峰命名法，且动词开头
- 常量命名使用全大写字母和下划线分隔
- 每个类和方法都要有适当的注释，说明其功能和用途
- 接口地址尽量要符合 RESTful API 设计原则，使用 HTTP 方法（GET、POST、PUT、DELETE）来表示不同的操作


## 其他要求

- 代码注释中文
- 异常信息是用英文
- 新增方法需要添加 Javadoc 注释

