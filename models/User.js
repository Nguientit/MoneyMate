const mongoose = require('mongoose');
const Schema = mongoose.Schema;

const userSchema = new Schema({
    username: {
        type: String,
        required: true,
        unique: true
    },
    email: {
        type: String,
        required: true,
        unique: true
    },
    passwordHash: { // Sẽ hash bằng bcrypt
        type: String,
        required: true
    },
    monthlyBudget: {
        type: Number,
        default: 10000000 // Ngân sách 10 triệu
    },
    createdAt: {
        type: Date,
        default: Date.now
    },
    pinHash: {
        type: String,
        required: false
    },
    isPinSet: {
        type: Boolean,
        default: false
    }
});

module.exports = mongoose.model('User', userSchema);