package com.example.UserService;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private final MemberRepository repo;

    public UserController(MemberRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public Member add(@RequestBody Member member) {
        return repo.save(member);
    }

    @GetMapping
    public List<Member> all() {
        return repo.findAll();
    }
}