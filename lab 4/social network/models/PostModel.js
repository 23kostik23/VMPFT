const db = require('../db');

class PostModel {
    static async create(userId, content, imageUrl = null) {
        const query = `
            INSERT INTO posts (user_id, content, image_url)
            VALUES ($1, $2, $3)
            RETURNING *;
        `;
        const values = [userId, content, imageUrl];
        
        try {
            const result = await db.query(query, values);
            return result.rows[0];
        } catch (error) {
            console.error('Ошибка при создании поста:', error);
            throw error;
        }
    }

    static async searchAndFilter({ keyword, userId, limit = 10, offset = 0 }) {
        let query = `
            SELECT p.id, p.user_id, p.content, p.image_url, p.created_at,
                   COALESCE(
                       json_agg(
                           json_build_object(
                               'id', c.id,
                               'user_id', c.user_id,
                               'content', c.content,
                               'created_at', c.created_at
                           ) ORDER BY c.created_at ASC
                       ) FILTER (WHERE c.id IS NOT NULL), '[]'::json
                   ) as comments
            FROM posts p
            LEFT JOIN comments c ON p.id = c.post_id
            WHERE 1=1
        `;
        const values = [];
        let paramIndex = 1;

        if (userId) {
            query += ` AND p.user_id = $${paramIndex}`;
            values.push(userId);
            paramIndex++;
        }

        if (keyword) {
            query += ` AND p.content ILIKE $${paramIndex}`;
            values.push(`%${keyword}%`);
            paramIndex++;
        }

        query += ` GROUP BY p.id ORDER BY p.created_at DESC LIMIT $${paramIndex} OFFSET $${paramIndex + 1}`;
        values.push(limit, offset);

        try {
            const result = await db.query(query, values);
            return result.rows;
        } catch (error) {
            console.error('Помилка при пошуку постів:', error);
            throw error;
        }
    }
}

module.exports = PostModel;