# 发布流程

每次影响玩家的改动，向 [release-notes.d](release-notes.d/) 添加独立的 Markdown 条目。旧条目留作历史，不改名、不覆盖；每次发布只读取与上一个正式版本相比新增的条目。

当新正式标签已创建、指向通过验证的提交后，生成更新日志并创建 GitHub Release 草稿。例如上版为 `v1.0.0`、新版为 `v1.0.1`：

```sh
python3 tools/release_notes.py v1.0.0 v1.0.1 > release-notes.md &&
  gh release create v1.0.1 --verify-tag --draft --notes-file release-notes.md
```

审核草稿、APK 和 SHA-256 后再正式发布。合入 `main` 不会自动创建标签或发布 Release。浅克隆需先获取两个标签之间的历史。
