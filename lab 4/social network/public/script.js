document.addEventListener('DOMContentLoaded', () => {
    const createPostForm = document.getElementById('create-post-form');
    const searchBtn = document.getElementById('search-btn');
    const postsFeed = document.getElementById('posts-feed');

    async function loadPosts() {
        const keyword = document.getElementById('search-keyword').value;
        const userId = document.getElementById('filter-user-id').value;

        let url = `/api/posts/search?keyword=${encodeURIComponent(keyword)}`;
        if (userId) url += `&userId=${userId}`;

        try {
            const response = await fetch(url);
            const posts = await response.json();

            postsFeed.innerHTML = '';

            if (posts.length === 0) {
                postsFeed.innerHTML = '<p style="text-align:center; color:gray;">Пости не знайдено</p>';
                return;
            }

            posts.forEach(post => {
                let commentsHtml = '';
                if (post.comments && post.comments.length > 0) {
                    commentsHtml = `<div class="comments-list" style="margin-top: 10px;">`;
                    post.comments.forEach(comment => {
                        commentsHtml += `
                            <div class="comment-item" style="background: #f0f2f5; padding: 8px; border-radius: 6px; margin-top: 5px; font-size: 0.9rem;">
                                <strong>Користувач ID ${comment.user_id}:</strong> ${comment.content}
                                <span style="color: gray; font-size: 0.75rem; float: right;">${new Date(comment.created_at).toLocaleTimeString()}</span>
                            </div>
                        `;
                    });
                    commentsHtml += `</div>`;
                } else {
                    commentsHtml = `<p style="color: gray; font-size: 0.85rem; font-style: italic; margin-top: 10px;">Коментарів ще немає</p>`;
                }

                const postElement = document.createElement('div');
                postElement.className = 'post-card';
                
                postElement.innerHTML = `
                    <div class="post-meta">Автор ID: ${post.user_id} | ${new Date(post.created_at).toLocaleString()}</div>
                    <p style="font-size: 1.05rem; margin: 5px 0;">${post.content}</p>
                    ${post.image_url ? `<img src="${post.image_url}" class="post-image">` : ''}
                    
                    <div class="comment-section">
                        <h4 style="font-size: 0.95rem; margin: 10px 0 5px 0;">Коментарі:</h4>
                        ${commentsHtml}
                        
                        <form class="comment-form" data-post-id="${post.id}">
                            <input type="number" placeholder="Ваш ID" class="comment-user-id" style="width: 80px;" value="1" required>
                            <input type="text" placeholder="Написати коментар..." class="comment-text" required>
                            <button type="submit" class="btn" style="width: auto;">Відправити</button>
                        </form>
                    </div>
                `;
                postsFeed.appendChild(postElement);
            });

            addCommentFormListeners();

        } catch (error) {
            console.error('Помилка при завантаженні постів:', error);
        }
    }

    createPostForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        const userId = document.getElementById('post-user-id').value;
        const content = document.getElementById('post-content').value;
        const imageUrl = document.getElementById('post-image').value || null;

        try {
            const response = await fetch('/api/posts', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ userId, content, imageUrl })
            });

            if (response.ok) {
                createPostForm.reset();
                document.getElementById('post-user-id').value = userId; 
                loadPosts(); 
            } else {
                alert('Помилка при створенні посту. Перевірте, чи існує користувач із таким ID.');
            }
        } catch (error) {
            console.error(error);
        }
    });

    function addCommentFormListeners() {
        const commentForms = document.querySelectorAll('.comment-form');
        commentForms.forEach(form => {
            form.addEventListener('submit', async (e) => {
                e.preventDefault();
                
                const postId = form.getAttribute('data-post-id');
                const userId = form.querySelector('.comment-user-id').value;
                const content = form.querySelector('.comment-text').value;

                try {
                    const response = await fetch('/api/comments', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({ postId, userId, content })
                    });

                    if (response.ok) {
                        form.querySelector('.comment-text').value = ''; 
                        loadPosts(); 
                    } else {
                        alert('Помилка! Переконайтеся, що ID користувача існує в базі даних.');
                    }
                } catch (error) {
                    console.error(error);
                }
            });
        });
    }

    searchBtn.addEventListener('click', loadPosts);
    loadPosts(); 
});