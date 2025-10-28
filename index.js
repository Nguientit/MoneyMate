const express = require('express');
const mongoose = require('mongoose');
const bodyParser = require('body-parser');
const cors = require('cors');
require('dotenv').config();

// Import API Routes
const authRoutes = require('./routes/authRoutes');
const transactionRoutes = require('./routes/transactionRoutes');
const aiRoutes = require('./routes/aiRoutes');
const reportRoutes = require('./routes/reportRoutes');

const app = express();
// Lấy PORT và MONGO_URI từ file .env
const PORT = process.env.PORT || 5000;
const MONGO_URI = process.env.MONGO_URI;

// Kiểm tra MONGO_URI
if (!MONGO_URI) {
    console.error("LỖI: Biến môi trường MONGO_URI chưa được thiết lập trong file .env!");
    process.exit(1);
}

// Middlewares
app.use(cors());
app.use(bodyParser.json());

// Sử dụng các API Routes
app.use('/api/auth', authRoutes);
app.use('/api/transactions', transactionRoutes);
app.use('/api/ai', aiRoutes);
app.use('/api/reports', reportRoutes);

// Route cơ bản
app.get('/', (req, res) => {
  res.send('Hello FinanAI API!');
});

// Kết nối MongoDB và Khởi động Server
mongoose.connect(MONGO_URI)
.then(() => {
    console.log('Đã kết nối MongoDB thành công!');
    app.listen(PORT, () => {
        console.log(`Server đang chạy trên cổng ${PORT}`);
    });
})
.catch((err) => {
    console.error('Kết nối MongoDB thất bại:', err);
    process.exit(1);
});
