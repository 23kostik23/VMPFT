const db = require('../db');

class CommentModel {
    static async create(postId, userId, content) {
        const query = `
            INSERT INTO comments (post_id, user_id, content)
            VALUES ($1, $2, $3)
            RETURNING *;
        `;
        const values = [postId, userId, content];
        
        try {
            const result = await db.query(query, values);
            return result.rows[0];
        } catch (error) {
            console.error('Ошибка при создании комментария:', error);
            throw error;
        }
    }
}

module.exports = CommentModel;