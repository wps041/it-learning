# Git 协作工作流手册

1. 开工前用 git status 查看工作区，确认已有改动的归属。
2. 用 git switch -c feature/short-name 创建功能分支。
3. 使用 git diff 与 git diff --staged 分别检查未暂存和已暂存的修改。
4. 以一个可以解释的改动为单位提交，并在提交信息里写清目的。
5. 合并冲突时理解两边的意图，处理后重新执行测试。

## 练习

在两个分支上修改同一个 README 段落，尝试合并后保留双方都需要的信息。用 git log --oneline --graph 检查最终历史。
