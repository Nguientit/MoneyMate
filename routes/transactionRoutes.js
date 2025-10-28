const express = require('express');
const router = express.Router();
const mongoose = require('mongoose');
const Transaction = require('../models/Transaction');
const { protect } = require('../middleware/authMiddleware');

// Áp dụng middleware 'protect' cho API batch-save
// Bất kỳ yêu cầu nào đến '/batch-save' phải đi qua 'protect' trước
router.post('/batch-save', protect, async (req, res) => { // <-- THÊM 'protect' VÀO ĐÂY
    try {
        const transactionsData = req.body;

        // **SỬA LỖI:** Lấy userId từ req.user (do middleware gắn vào), KHÔNG dùng fakeUserId
        const userId = req.user._id;
        if (!userId) {
             return res.status(401).json({ message: 'Không xác định được người dùng từ token.' });
        }

        const transactionsToSave = transactionsData.map(tx => ({
                    ...tx, userId: userId, date: new Date(tx.date || Date.now())
                }));

        const savedTransactions = await Transaction.insertMany(transactionsToSave);
        console.log(`User ${userId} saved ${savedTransactions.length} transactions.`);
        res.status(201).json({
            success: true,
            message: `Successfully saved ${savedTransactions.length} transactions.`
        });

    } catch (error) {
        console.error('Error saving batch transactions:', error);
        res.status(500).json({ success: false, message: 'Failed to save transactions' });
    }
});

router.post('/', protect, async (req, res) => {
     try {
         const { type, category, description, amount, date } = req.body;
         const userId = req.user._id;

         if (!type || !category || !description || amount == null || !date) {
             return res.status(400).json({ message: 'Thiếu thông tin giao dịch.' });
         }

         const newTransaction = new Transaction({
             userId, type, category, description, amount, date: new Date(date)
         });

         const savedTransaction = await newTransaction.save();
         console.log(`User ${userId} saved single transaction.`);
         res.status(201).json(savedTransaction);

     } catch (error) {
         console.error('Error saving single transaction:', error);
         res.status(500).json({ success: false, message: 'Failed to save transaction' });
     }
});

// --- API MỚI: GET /?date=YYYY-MM-DD (Lấy giao dịch theo ngày) ---
router.get('/', protect, async (req, res) => {
    try {
        const { date } = req.query; // Get date from query param
        const userId = req.user._id; // Get userId from middleware

        if (!date) {
            return res.status(400).json({ message: 'Vui lòng cung cấp ngày (YYYY-MM-DD).' });
        }

        // Calculate start and end date (UTC)
        const startDate = new Date(`${date}T00:00:00.000Z`);
        const endDate = new Date(startDate);
        endDate.setDate(startDate.getDate() + 1);

        // Find transactions in MongoDB
        const transactions = await Transaction.find({
            userId: userId,
            date: { $gte: startDate, $lt: endDate }
        }).sort({ date: -1 }); // Sort by newest first (optional)

        res.status(200).json(transactions); // Return the array of transactions

    } catch (error) {
        console.error('Lỗi lấy giao dịch theo ngày:', error);
        res.status(500).json({ message: 'Lỗi server khi lấy giao dịch.' });
    }
});

module.exports = router;
