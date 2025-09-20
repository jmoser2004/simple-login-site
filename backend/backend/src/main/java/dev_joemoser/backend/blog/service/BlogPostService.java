package dev_joemoser.backend.blog.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dev_joemoser.backend.blog.dto.PostBlogRequest;
import dev_joemoser.backend.blog.model.BlogPost;
import dev_joemoser.backend.blog.repository.BlogPostRepository;

@Service
public class BlogPostService
{
    private BlogPostRepository blogPostRepository;

    @Autowired
    public BlogPostService(BlogPostRepository blogPostRepository)
    {
        this.blogPostRepository = blogPostRepository;
    }

    public boolean createPost(PostBlogRequest request)
    {
        if(blogPostRepository.existsByTitle(request.title)) return false;

        BlogPost blogPost = BlogPost.builder()
                                    .title(request.title)
                                    .content(request.content)
                                    .timestamp(LocalDateTime.now())
                                    .build();
        
        blogPostRepository.save(blogPost);
        return true;
    }

    public BlogPost getPost(Long id)
    {
        Optional<BlogPost> optBlogPost = blogPostRepository.findById(id);

        if(optBlogPost.isEmpty()) return null;
        return optBlogPost.get();
    }

    public BlogPost getPost(String title)
    {
        Optional<BlogPost> optBlogPost = blogPostRepository.findByTitle(title);

        if(optBlogPost.isEmpty()) return null;
        return optBlogPost.get();
    }

    public List<BlogPost> getAllPosts()
    {
        return blogPostRepository.findAll();
    }
}
