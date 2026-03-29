# Contributing to Women Safety Shield

First off, thank you for considering contributing to Women Safety Shield! It's people like you that make this app better for everyone.

## Code of Conduct

This project and everyone participating in it is governed by our commitment to creating a safe and welcoming environment for all contributors.

## How Can I Contribute?

### Reporting Bugs

Before creating bug reports, please check the existing issues to avoid duplicates. When you create a bug report, include as many details as possible:

- **Use a clear and descriptive title**
- **Describe the exact steps to reproduce the problem**
- **Provide specific examples**
- **Describe the behavior you observed and what you expected**
- **Include screenshots if possible**
- **Include your Android version and device model**

### Suggesting Enhancements

Enhancement suggestions are tracked as GitHub issues. When creating an enhancement suggestion, include:

- **Use a clear and descriptive title**
- **Provide a detailed description of the suggested enhancement**
- **Explain why this enhancement would be useful**
- **List any similar features in other apps**

### Pull Requests

1. Fork the repo and create your branch from `main`
2. If you've added code that should be tested, add tests
3. Ensure the test suite passes
4. Make sure your code follows the existing style
5. Write a clear commit message
6. Include relevant issue numbers in the PR description

## Development Setup

1. **Prerequisites**
   - Android Studio Hedgehog or later
   - JDK 17
   - Android SDK 34

2. **Clone the repository**
   ```bash
   git clone https://github.com/Aryansingh7250/Women-Safety-android-app.git
   cd Women-Safety-android-app
   ```

3. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory

4. **Build the project**
   ```bash
   ./gradlew assembleDebug
   ```

## Coding Standards

### Kotlin Style Guide

- Follow the [official Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Keep functions small and focused
- Add comments for complex logic

### Compose Guidelines

- Use `remember` for state that should survive recomposition
- Prefer `LaunchedEffect` for side effects
- Keep composables small and reusable
- Use `Modifier` parameters for customization

### Architecture

- Follow MVVM architecture pattern
- Keep business logic in ViewModels
- Use Repository pattern for data access
- Separate UI, domain, and data layers

## Commit Messages

- Use the present tense ("Add feature" not "Added feature")
- Use the imperative mood ("Move cursor to..." not "Moves cursor to...")
- Limit the first line to 72 characters
- Reference issues and pull requests after the first line

Example:
```
Add volume button trigger feature

- Implement volume button press detection
- Add settings toggle for volume trigger
- Update documentation

Fixes #123
```

## Testing

- Write unit tests for ViewModels and utility functions
- Write UI tests for critical user flows
- Test on multiple Android versions
- Test on different screen sizes

## Documentation

- Update README.md if you change functionality
- Add KDoc comments for public APIs
- Update inline comments for complex logic
- Include screenshots for UI changes

## Feature Branches

- `feature/` - New features
- `bugfix/` - Bug fixes
- `hotfix/` - Urgent fixes
- `refactor/` - Code refactoring
- `docs/` - Documentation updates

## Review Process

1. All submissions require review
2. We may suggest changes or improvements
3. Be patient and respectful during reviews
4. Address feedback promptly

## Priority Areas

We especially welcome contributions in these areas:

- **Accessibility improvements**
- **Localization/translations**
- **Performance optimizations**
- **UI/UX enhancements**
- **Test coverage**
- **Documentation**

## Questions?

Feel free to open an issue with the "question" label if you need help or clarification.

## Recognition

Contributors will be recognized in:
- README.md contributors section
- Release notes
- App credits (for significant contributions)

Thank you for contributing to Women Safety Shield! 💖
