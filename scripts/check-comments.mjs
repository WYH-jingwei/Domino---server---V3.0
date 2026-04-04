/** 评论区列表检测（手册 1.7） */
const base = process.env.API_BASE || "http://localhost:8080";
const res = await fetch(`${base}/api/v1/comments?targetType=word&targetId=apple`);
console.log("status=", res.status);
process.exit(res.ok ? 0 : 1);
