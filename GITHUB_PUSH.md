# 推送到 GitHub 的步骤

## 仓库地址

- **HTTPS**: https://github.com/zhouh007/MqDlqDemo.git  
- **SSH**: git@github.com:zhouh007/MqDlqDemo.git  

本地已执行：`git init`、`git add`、`git commit`、`git remote add origin`、`git branch -M main`。

## 你只需在本地执行推送

在项目根目录 `mq-dlq-demo` 下打开终端，执行：

```bash
git push -u origin main
```

若远程已有内容（如 README），首次推送可能被拒绝，可先合并再推：

```bash
git pull origin main --allow-unrelated-histories
# 若有冲突，解决后 git add . && git commit
git push -u origin main
```

## 若推送时要求登录

- **HTTPS**：会提示输入 GitHub 用户名和密码；密码处需使用 [Personal Access Token](https://github.com/settings/tokens)（不再支持账号密码）。
- **SSH**：需已配置 SSH 公钥到 GitHub，使用 `git@github.com:用户名/mq-dlq-demo.git` 形式的地址。

完成以上步骤后，代码即会出现在你的 GitHub 仓库中。
