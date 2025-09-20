package dev_joemoser.backend.blog.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import dev_joemoser.backend.blog.model.BlogPost;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long>
{
    public Optional<BlogPost> findByTitle(String title);

    public boolean existsByTitle(String title);
}
