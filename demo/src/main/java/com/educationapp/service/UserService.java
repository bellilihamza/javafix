package com.educationapp.service;

import com.educationapp.model.User;
import com.educationapp.repository.UserRepository;

import java.util.List;
import java.util.Optional;

public class UserService {

    private UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepository();
    }

    public void addUser(User user) {
        if (user.getName() == null || user.getName().isEmpty()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide.");
        }
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new IllegalArgumentException("L'email ne peut pas être vide.");
        }
        userRepository.add(user);
    }

    public void updateUser(User user) {
        userRepository.update(user);
    }

    public void deleteUser(int id) {
        userRepository.delete(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> login(String email, String password) {
        return Optional.ofNullable(userRepository.findByEmailAndPassword(email, password));
    }

    public List<User> getEtudiants() {
        return userRepository.findAll().stream()
            .filter(u -> "etudiant".equalsIgnoreCase(u.getRole()))
            .collect(java.util.stream.Collectors.toList());
    }

    public List<String> getProfesseurs() {
        return userRepository.findAll().stream()
            .filter(u -> "professeur".equalsIgnoreCase(u.getRole()))
            .map(u -> u.getName())
            .collect(java.util.stream.Collectors.toList());
    }
}
