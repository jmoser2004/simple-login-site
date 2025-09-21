package dev_joemoser.backend.blog.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev_joemoser.backend.blog.dto.PostBlogRequest;
import dev_joemoser.backend.blog.model.BlogPost;
import dev_joemoser.backend.blog.service.BlogPostService;

@RestController
@RequestMapping("/api")
public class BlogController
{
    private BlogPostService blogPostService;

    @Autowired
    public BlogController(BlogPostService blogPostService)
    {
        this.blogPostService = blogPostService;
    }

    @GetMapping("/blog")
    public ResponseEntity<?> displayAllPosts()
    {
        Map<String, List<BlogPost>> response = Map.of("posts", blogPostService.getAllPosts());

        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/blog/{id}")
    public ResponseEntity<?> displayPostById(@PathVariable String id)
    {
        Long longId = Long.valueOf(id);

        BlogPost blogPost = blogPostService.getPost(longId);
        if(blogPost == null) return ResponseEntity.status(404).body("Blog post with id " + id + " not found.");

        return ResponseEntity.ok().body(Map.of("post", blogPost));
    }

    @PostMapping("/admin/createBlogPost")
    public ResponseEntity<?> createBlogPost(@RequestBody PostBlogRequest request)
    {
        boolean success = blogPostService.createPost(request);

        if(success) return ResponseEntity.ok().body("Successful post!");
        return ResponseEntity.status(401).body("Error!");
    }
}
