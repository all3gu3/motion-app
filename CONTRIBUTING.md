# Contributing to Motion Music

Thank you for your interest in contributing to Motion Music! This document provides guidelines and instructions for contributing.

## Code of Conduct

- Be respectful and inclusive
- Welcome newcomers and help them learn
- Focus on constructive feedback
- Respect different viewpoints and experiences

## How to Contribute

### Reporting Bugs

1. **Check existing issues** to avoid duplicates
2. **Use the bug report template** when creating an issue
3. **Include details**:
   - Device model and Android version
   - Steps to reproduce
   - Expected vs actual behavior
   - Screenshots if applicable
   - Logcat output if available

### Suggesting Features

1. **Check existing feature requests** first
2. **Describe the feature** clearly
3. **Explain the use case** and benefits
4. **Consider implementation** complexity

### Pull Requests

#### Before Starting

1. **Open an issue** to discuss major changes
2. **Check the project board** for ongoing work
3. **Read the documentation**:
   - `README.md`
   - `docs/ARCHITECTURE.md`
   - `docs/DEVELOPMENT_GUIDE.md`
   - `.cursorrules`

#### Development Process

1. **Fork the repository**
```bash
git clone https://github.com/yourusername/golden-trash.git
cd golden-trash
```

2. **Create a feature branch**
```bash
git checkout -b feature/your-feature-name
```

3. **Follow the architecture**:
   - Use MVVM pattern
   - Follow SOLID principles
   - Maintain layer separation
   - See `.cursorrules` for guidelines

4. **Write clean code**:
   - Follow Kotlin conventions
   - Add KDoc comments for public APIs
   - Keep functions small and focused
   - Use meaningful names

5. **Add tests**:
   - Unit tests for business logic
   - UI tests for user interactions
   - Maintain test coverage

6. **Update documentation**:
   - Update README if needed
   - Update API docs for new features
   - Add code comments for complex logic

7. **Commit your changes**:
```bash
git add .
git commit -m "feat: add new feature"
```

Follow conventional commits:
- `feat:` New features
- `fix:` Bug fixes
- `docs:` Documentation changes
- `refactor:` Code refactoring
- `test:` Test additions/changes
- `style:` Code style changes
- `perf:` Performance improvements
- `chore:` Build/tooling changes

8. **Push to your fork**:
```bash
git push origin feature/your-feature-name
```

9. **Create a Pull Request**:
   - Use a clear title and description
   - Reference related issues
   - Explain what changed and why
   - Include screenshots for UI changes

#### PR Checklist

- [ ] Code follows project style guidelines
- [ ] Self-review completed
- [ ] Comments added for complex code
- [ ] Documentation updated
- [ ] Tests added/updated
- [ ] All tests pass
- [ ] No new warnings or errors
- [ ] Follows MVVM architecture
- [ ] Adheres to SOLID principles

### Code Review Process

1. **Maintainers will review** your PR
2. **Address feedback** promptly
3. **Update your PR** as needed
4. **Once approved**, it will be merged

## Development Guidelines

### Architecture

- **MVVM Pattern**: Model-View-ViewModel
- **Clean Architecture**: Separation of concerns
- **SOLID Principles**: See `.cursorrules`

### Code Style

- **Kotlin**: Follow official Kotlin style guide
- **Formatting**: Use Android Studio formatter
- **Naming**: Descriptive and consistent
- **Comments**: KDoc for public APIs

### Testing

- **Unit Tests**: Test business logic
- **UI Tests**: Test user interactions
- **Coverage**: Aim for >80% coverage
- **Mocking**: Use appropriate mocking frameworks

### Documentation

- **Code Comments**: Explain "why", not "what"
- **KDoc**: Document public APIs
- **README**: Keep up to date
- **Architecture Docs**: Update for major changes

## Project Structure

```
app/src/main/java/com/goldentrash/motionmusic/
├── domain/           # Business logic
│   ├── model/       # Domain models
│   ├── repository/  # Repository interfaces
│   └── usecase/     # Use cases
├── data/            # Data layer
│   └── repository/  # Repository implementations
└── presentation/    # UI layer
    ├── viewmodel/   # ViewModels
    └── ui/          # Compose UI
```

## Areas for Contribution

### Beginner-Friendly

- Documentation improvements
- UI/UX enhancements
- Bug fixes
- Test coverage
- Code comments

### Intermediate

- New sensor types
- Data filtering algorithms
- Performance optimizations
- Accessibility improvements
- Internationalization

### Advanced

- Audio synthesis engine
- Complex gesture recognition
- Real-time visualizations
- Recording and playback
- Advanced DSP algorithms

## Getting Help

- **Documentation**: Start with `docs/`
- **Issues**: Ask questions in GitHub issues
- **Discussions**: Use GitHub Discussions
- **Code**: Read existing code for examples

## Recognition

Contributors will be:
- Listed in CONTRIBUTORS.md
- Mentioned in release notes
- Credited in the app (for major contributions)

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

## Questions?

Feel free to open an issue with the "question" label if you need help or clarification.

Thank you for contributing to Motion Music! 🎵

