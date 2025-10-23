# TODO: Remove Onboarding Feature

## Backend Changes
- [x] Remove onboarding endpoint from AuthController.java
- [x] Delete OnboardingRequest.java
- [x] Remove completeOnboarding method from AuthService.java
- [x] Update User.java - remove onboardingCompleted, workload, weeklyGoal fields
- [x] Update register method in AuthService.java - remove setOnboardingCompleted(true)

## Frontend Changes
- [x] Delete Onboarding.jsx
- [x] Delete Onboarding.css
- [x] Delete OnboardingComponent.jsx
- [x] Delete OnboardingComponent.css
- [x] Remove /onboarding route from main.jsx
- [x] Update Login.jsx - remove onboardingCompleted check, always redirect to /dashboard
- [x] Update Register.jsx - remove nav("/onboarding")
- [x] Update Dashboard.jsx - remove onboarding mention

## Followup
- [ ] Test the application to ensure no runtime errors
- [ ] If using a database, update schema to remove onboarding-related columns
