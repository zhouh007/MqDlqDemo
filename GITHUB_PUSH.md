# 推送到 GitHub 的步骤

## 1. 在 GitHub 上创建新仓库

- 打开 https://github.com/new
- 仓库名可填：`mq-dlq-demo`
- 不要勾选 “Add a README”（本地已有）
- 创建后记下仓库地址，例如：`https://github.com/你的用户名/mq-dlq-demo.git`

## 2. 在本地项目目录执行

在项目根目录 `mq-dlq-demo` 下打开终端（PowerShell 或 CMD），执行：

```bash
git init
git add .
git commit -m "feat: RabbitMQ 死信队列与异常分类处理示例"
git branch -M main
git remote add origin https://github.com/你的用户名/mq-dlq-demo.git
git push -u origin main
```

将 `你的用户名` 替换为你的 GitHub 用户名；若使用 SSH 地址，将 `origin` 的 URL 改为 `git@github.com:你的用户名/mq-dlq-demo.git`。

## 3. 若推送时要求登录

- **HTTPS**：会提示输入 GitHub 用户名和密码；密码处需使用 [Personal Access Token](https://github.com/settings/tokens)（不再支持账号密码）。
- **SSH**：需已配置 SSH 公钥到 GitHub，使用 `git@github.com:用户名/mq-dlq-demo.git` 形式的地址。

完成以上步骤后，代码即会出现在你的 GitHub 仓库中。
