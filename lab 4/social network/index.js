const express = require('express');
const path = require('path');
const PostModel = require('./models/PostModel');
const CommentModel = require('./models/CommentModel');

const app = express();
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'), (err) => {
        if (err) {
            console.error("Ошибка отправки index.html:", err);
            res.status(500).send("Файл index.html не найден внутри папки public!");
        }
    });
});

app.post('/api/posts', async (req, res) => {
    try {
        const { userId, content, imageUrl } = req.body;
        const newPost = await PostModel.create(userId, content, imageUrl);
        res.status(201).json(newPost);
    } catch (error) {
        res.status(500).json({ error: 'Не удалось создать пост' });
    }
});

app.post('/api/comments', async (req, res) => {
    try {
        const { postId, userId, content } = req.body;
        const newComment = await CommentModel.create(postId, userId, content);
        res.status(201).json(newComment);
    } catch (error) {
        res.status(500).json({ error: 'Не удалось создать комментарий' });
    }
});

app.get('/api/posts/search', async (req, res) => {
    try {
        const { keyword, userId } = req.query;
        const posts = await PostModel.searchAndFilter({ 
            keyword, 
            userId: userId ? parseInt(userId) : null 
        });
        res.status(200).json(posts);
    } catch (error) {
        res.status(500).json({ error: 'Ошибка при поиске постов' });
    }
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
    console.log(`Сервер запущен: http://localhost:${PORT}`);
});