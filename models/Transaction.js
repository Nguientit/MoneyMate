const mongoose = require('mongoose');
const Schema = mongoose.Schema;

const transactionSchema = new Schema({
    // Liên kết giao dịch này với một User
    userId: {
        type: Schema.Types.ObjectId,
        ref: 'User', // Tham chiếu đến model 'User'
        required: true
    },
    type: { // 'expense' (chi) hoặc 'income' (thu)
        type: String,
        enum: ['expense', 'income'],
        required: true
    },
    category: {
        type: String,
        required: true
    },
    description: {
        type: String,
        required: true
    },
    amount: { // Thu là số dương, Chi là số âm
        type: Number,
        required: true
    },
    date: { // Ngày diễn ra giao dịch
        type: Date,
        required: true
    }
});

module.exports = mongoose.model('Transaction', transactionSchema);