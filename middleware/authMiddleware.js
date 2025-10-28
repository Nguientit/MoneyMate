// File mới: middleware/authMiddleware.js
const jwt = require('jsonwebtoken');
const User = require('../models/User'); // Import User model để kiểm tra user tồn tại

const protect = async (req, res, next) => {
    let token;

    // 1. Kiểm tra xem Header 'Authorization' có tồn tại và bắt đầu bằng 'Bearer' không
    if (req.headers.authorization && req.headers.authorization.startsWith('Bearer')) {
        try {
            // 2. Lấy token từ header (loại bỏ 'Bearer ')
            token = req.headers.authorization.split(' ')[1];

            // 3. Xác minh token bằng secret key
            const secretKey = process.env.JWT_SECRET;
            if (!secretKey) {
                console.error("LỖI: JWT_SECRET chưa được thiết lập trong .env");
                return res.status(500).json({ message: 'Lỗi cấu hình server.' });
            }
            const decoded = jwt.verify(token, secretKey);

            // 4. Lấy thông tin user từ token (loại bỏ password) và gắn vào request
            // Chúng ta đã lưu userId trong payload khi tạo token
            req.user = await User.findById(decoded.userId).select('-passwordHash');

            if (!req.user) {
                 return res.status(401).json({ message: 'Token hợp lệ nhưng không tìm thấy user.' });
            }

            // 5. Cho phép yêu cầu đi tiếp đến API thực sự
            next();

        } catch (error) {
            console.error('Lỗi xác thực token:', error.message);
            // Nếu token sai hoặc hết hạn, jwt.verify sẽ báo lỗi
            res.status(401).json({ message: 'Token không hợp lệ hoặc đã hết hạn.' });
        }
    }

    // Nếu không có token hoặc không đúng định dạng 'Bearer'
    if (!token) {
        res.status(401).json({ message: 'Không có quyền truy cập, vui lòng đăng nhập.' });
    }
};

module.exports = { protect };
