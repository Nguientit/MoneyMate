// File mới
const express = require('express');
const router = express.Router();
const Transaction = require('../models/Transaction');
const User = require('../models/User');
const { protect } = require('../middleware/authMiddleware');

// API Endpoint: GET /api/reports/summary
// Tính toán và trả về dữ liệu tóm tắt cho màn hình Báo cáo
router.get('/summary', protect, async (req, res) => {
    try {
        const userId = req.user._id; // Lấy userId từ token
        const user = req.user;       // Middleware đã lấy thông tin user

        if (!user) return res.status(404).json({ message: 'User not found' });

        // Lấy tất cả giao dịch (có thể tối ưu sau nếu cần lọc theo tháng)
        const transactions = await Transaction.find({ userId: userId });

        let totalExpense = 0;
        let totalIncome = 0;
        transactions.forEach(tx => {
            if (tx.type === 'expense') totalExpense += tx.amount;
            else if (tx.type === 'income') totalIncome += tx.amount;
        });

        // **SỬA LỖI: Lấy monthlyBudget từ user thay vì gán cứng**
        const monthlyBudget = user.monthlyBudget || 0; // Lấy từ user, mặc định là 0 nếu chưa set

        const totalNet = totalIncome + totalExpense;
        // Tính remainingBudget dựa trên budget thật
        const remainingBudget = monthlyBudget + totalExpense; // (Vì totalExpense đã âm)

        res.status(200).json({
            success: true,
            totalExpense,
            totalIncome,
            totalNet,
            monthlyBudget,
            remainingBudget
        });
    } catch (error) {
         console.error('Error fetching report summary:', error);
         res.status(500).json({ success: false, message: 'Failed to fetch summary' });
    }
});

// --- API MỚI: GET /api/reports/category-breakdown ---
// Ví dụ query: /api/reports/category-breakdown?type=expense&month=2025-10
router.get('/category-breakdown', protect, async (req, res) => {
    try {
        const { type, month } = req.query;
        if (!type || !month || !['expense', 'income'].includes(type)) {
             return res.status(400).json({ message: 'Invalid query parameters.' });
        }

        const userId = req.user._id; // Lấy userId từ token

        const startDate = new Date(`${month}-01T00:00:00.000Z`);
        const endDate = new Date(startDate);
        endDate.setMonth(startDate.getMonth() + 1);

        // 1. Tính tổng (Đã sửa lỗi: dùng userId thay vì fakeUserId)
        let totalAmountInMonth = 0;
        const totalResult = await Transaction.aggregate([
            { $match: {
                userId: userId, // **SỬ DỤNG userId THẬT**
                type: type,
                date: { $gte: startDate, $lt: endDate }
            }},
            { $group: { _id: null, total: { $sum: "$amount" } }}
        ]);
        // ... (phần còn lại của tính tổng giữ nguyên) ...
         if (totalResult.length > 0) {
             totalAmountInMonth = totalResult[0].total;
             if (type === 'expense') totalAmountInMonth = Math.abs(totalAmountInMonth);
         }
         if (totalAmountInMonth === 0) return res.status(200).json([]);


        // 2. Tính breakdown (Đã sửa lỗi: dùng userId thay vì fakeUserId)
        const categoryBreakdown = await Transaction.aggregate([
            { $match: {
                userId: userId, // **SỬ DỤNG userId THẬT**
                type: type,
                date: { $gte: startDate, $lt: endDate }
            }},
            { $group: {
                _id: "$category",
                totalAmount: { $sum: "$amount" }
            }},
            { $sort: { totalAmount: type === 'expense' ? 1 : -1 } },
            { $project: {
                _id: 0, categoryName: "$_id", totalAmount: "$totalAmount",
                percentage: { $divide: [ type === 'expense' ? { $abs: "$totalAmount" } : "$totalAmount", totalAmountInMonth ]}
            }}
        ]);

        const finalResult = categoryBreakdown.map(item => ({ ...item, iconResId: 0 }));
        res.status(200).json(finalResult);

    } catch (error) {
        console.error('Error fetching category breakdown:', error);
        res.status(500).json({ success: false, message: 'Failed to fetch category breakdown' });
    }
});

module.exports = router;
