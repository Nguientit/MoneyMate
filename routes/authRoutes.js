const express = require('express');
const router = express.Router();
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const User = require('../models/User'); // Import User model
const { protect } = require('../middleware/authMiddleware'); // Import middleware

// --- API Đăng ký: POST /api/auth/register ---
router.post('/register', async (req, res) => {
    try {
        const { username, email, password } = req.body;

        if (!username || !email || !password) {
            return res.status(400).json({ message: 'Vui lòng cung cấp username, email và password.' });
        }

        const existingUser = await User.findOne({ $or: [{ username }, { email }] });
        if (existingUser) {
            return res.status(409).json({ message: 'Username hoặc Email đã được sử dụng.' });
        }

        const saltRounds = 10;
        const passwordHash = await bcrypt.hash(password, saltRounds);

        const newUser = new User({
            username,
            email,
            passwordHash
        });

        await newUser.save();

        res.status(201).json({ message: 'Đăng ký thành công!', userId: newUser._id });

    } catch (error) {
        console.error('Lỗi đăng ký:', error);
        res.status(500).json({ message: 'Đã xảy ra lỗi server khi đăng ký.' });
    }
});

// --- API Đăng nhập: POST /api/auth/login ---
router.post('/login', async (req, res) => {
    try {
        const { email, password } = req.body;

        if (!email || !password) {
            return res.status(400).json({ message: 'Vui lòng cung cấp email và password.' });
        }

        const user = await User.findOne({ email });
        if (!user) {
            return res.status(401).json({ message: 'Email hoặc mật khẩu không đúng.' });
        }

        const isPasswordCorrect = await bcrypt.compare(password, user.passwordHash);
        if (!isPasswordCorrect) {
            return res.status(401).json({ message: 'Email hoặc mật khẩu không đúng.' });
        }

        const payload = {
            userId: user._id,
            username: user.username
        };
        const secretKey = process.env.JWT_SECRET;
        if (!secretKey) {
             console.error("LỖI: JWT_SECRET chưa được thiết lập trong .env");
             return res.status(500).json({ message: 'Lỗi cấu hình server.' });
        }
        const options = {
            expiresIn: '1h'
        };

        const token = jwt.sign(payload, secretKey, options);

        // Đã sửa lỗi SyntaxError bằng cách đảm bảo không có dấu phẩy thừa
        res.status(200).json({
            message: 'Đăng nhập thành công!',
            token: token,
            userId: user._id,
            username: user.username,
            isPinSet: user.isPinSet // **TRẢ VỀ TRẠNG THÁI PIN**
        });

    } catch (error) {
        console.error('Lỗi đăng nhập:', error);
        res.status(500).json({ message: 'Đã xảy ra lỗi server khi đăng nhập.' });
    }
});

// --- API Cài đặt PIN: POST /api/auth/set-pin (Yêu cầu token) ---
router.post('/set-pin', protect, async (req, res) => {
    try {
        const { pin } = req.body;
        const userId = req.user._id;

        if (!pin || !/^\d{4}$/.test(pin)) {
            return res.status(400).json({ message: 'Mã PIN phải là 4 chữ số.' });
        }

        const saltRounds = 10;
        const pinHash = await bcrypt.hash(pin, saltRounds);

        const updatedUser = await User.findByIdAndUpdate(
            userId,
            { pinHash: pinHash, isPinSet: true },
            { new: true }
        );

        if (!updatedUser) {
            return res.status(404).json({ message: 'Không tìm thấy người dùng.' });
        }

        res.status(200).json({ message: 'Cài đặt mã PIN thành công.' });

    } catch (error) {
        console.error('Lỗi cài đặt PIN:', error);
        res.status(500).json({ message: 'Lỗi server khi cài đặt PIN.' });
    }
});

// --- API Xác thực PIN: POST /api/auth/verify-pin ---
router.post('/verify-pin', async (req, res) => {
    try {
        const { email, pin } = req.body;

        if (!email || !pin || !/^\d{4}$/.test(pin)) {
            return res.status(400).json({ message: 'Vui lòng cung cấp email và mã PIN (4 số).' });
        }

        const user = await User.findOne({ email });
        if (!user || !user.isPinSet || !user.pinHash) {
            return res.status(401).json({ message: 'Mã PIN không hợp lệ hoặc chưa được cài đặt.' });
        }

        const isPinCorrect = await bcrypt.compare(pin, user.pinHash);
        if (!isPinCorrect) {
            return res.status(401).json({ message: 'Mã PIN không đúng.' });
        }

        const payload = { userId: user._id, username: user.username };
        const secretKey = process.env.JWT_SECRET;
        if (!secretKey) {
             return res.status(500).json({ message: 'Lỗi cấu hình server.' });
        }
        const options = { expiresIn: '1h' };

        const token = jwt.sign(payload, secretKey, options);

        // Đã sửa lỗi SyntaxError bằng cách đảm bảo không có dấu phẩy thừa
        res.status(200).json({
            message: 'Xác thực PIN thành công!',
            token: token,
            userId: user._id,
            username: user.username,
            isPinSet: true
        });

    } catch (error) {
        console.error('Lỗi xác thực PIN:', error);
        res.status(500).json({ message: 'Lỗi server khi xác thực PIN.' });
    }
});

module.exports = router;