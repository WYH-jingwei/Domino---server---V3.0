/** 艾宾浩斯今日复习检测（手册 1.5） */
const base = process.env.API_BASE || "http://localhost:8080";
const res = await fetch(`${base}/api/v1/srs/today?userId=1`);
console.log("status=", res.status);
process.exit(res.ok ? 0 : 1);
