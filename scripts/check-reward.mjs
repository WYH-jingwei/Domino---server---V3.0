/** 学习奖励余额检测（手册 1.6） */
const base = process.env.API_BASE || "http://localhost:8080";
const res = await fetch(`${base}/api/v1/rewards/balance?userId=1`);
console.log("status=", res.status);
process.exit(res.ok ? 0 : 1);
