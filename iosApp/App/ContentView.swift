import SharedApp
import SwiftUI

private enum AuthStep {
    case login
    case register
    case verifyOtp
}

private enum AppPalette {
    static let bg = Color(red: 1.0, green: 0.992, blue: 0.969)
    static let surface = Color.white
    static let ink = Color(red: 0.109, green: 0.114, blue: 0.137)
    static let muted = Color(red: 0.373, green: 0.396, blue: 0.443)
    static let accent = Color(red: 0.961, green: 0.616, blue: 0.102)
    static let accentStrong = Color(red: 0.933, green: 0.498, blue: 0.102)
    static let line = Color(red: 0.91, green: 0.878, blue: 0.812)
    static let error = Color(red: 0.812, green: 0.243, blue: 0.243)
}

private struct LearningLesson: Decodable, Identifiable {
    let id: Int64
    let title: String
    let level: String
    let progressPercent: Int
    let completedUnits: Int
    let totalUnits: Int
}

private struct LearningUnit: Decodable, Identifiable {
    let id: Int64
    let title: String
    let type: String
    let status: String
}

private struct LearningUnitDetailItem: Decodable, Identifiable {
    let id: Int64
    let title: String
    let prompt: String
    let answer: String?
    let meaning: String?
}

private struct LearningUnitDetail: Decodable {
    let unitId: Int64
    let title: String
    let type: String
    let items: [LearningUnitDetailItem]
}

private struct PracticeAttemptSnapshot: Decodable {
    let id: Int64
    let level: String
    let examId: Int64
    let status: String
    let totalItems: Int
    let answeredItems: Int
    let correctItems: Int
    let score: Int?
    let durationMs: Int64?
    let startedAt: String?
    let submittedAt: String?
}

private struct PracticeAnswerSnapshot: Decodable, Identifiable {
    let questionItemId: Int64
    let selectedAnswer: Int
    let correctAnswer: Int?
    let isCorrect: Bool?

    var id: Int64 { questionItemId }
}

private struct UserProfileSnapshot: Decodable {
    let id: Int64
    let email: String
    let displayName: String
    let avatar: String?
    let avatarImageId: String?
    let firstName: String
    let lastName: String
    let role: String
    let loginMethod: String
    let status: String
    let level: String
    let streak: Int
    let lastStudyDate: String?
    let dateJoined: String?
}

private struct AvatarUploadSessionSnapshot: Decodable {
    let imageId: String
    let uploadUrl: String
    let method: String
    let headers: [String: String]
    let publicUrl: String?
    let expiresInSeconds: Int?
    let maxBytes: Int64?
}

private struct AvatarInfoSnapshot: Decodable {
    let avatar: String?
    let avatarImageId: String?
}

private struct CoursesAvailabilitySnapshot: Decodable {
    let status: String
    let message: String
    let code: Int?
}

private struct VocabularyItemSnapshot: Decodable {
    let id: Int64
    let word: String
    let meaning: String?
    let level: String
}

private struct GrammarItemSnapshot: Decodable {
    let id: Int64
    let title: String
    let meaning: String?
    let level: String
}

private struct KanjiItemSnapshot: Decodable {
    let id: Int64
    let symbol: String
    let meaning: String?
    let level: String
}

private struct ExampleItemSnapshot: Decodable {
    let id: Int64
    let content: String
    let meaning: String?
}

private struct ContentPageSnapshot<T: Decodable>: Decodable {
    let total: Int
    let next: String?
    let previous: String?
    let items: [T]
}

private enum ContentFeedSelection: String {
    case vocabulary = "Vocabulary"
    case grammar = "Grammar"
    case kanji = "Kanji"
    case example = "Example"
}

struct ContentView: View {
    let bridge: SharedAppBridge

    @State private var authStep: AuthStep = .login
    @State private var isAuthenticated = false
    @State private var loading = false

    @State private var email = ""
    @State private var password = ""
    @State private var displayName = ""
    @State private var otp = ""

    @State private var level = "-"
    @State private var streak = 0
    @State private var lastStudyDate = "-"
    @State private var profileName = "Learner"

    @State private var loadingLearningHome = false
    @State private var loadingUnits = false
    @State private var loadingUnitDetail = false
    @State private var savingProgress = false

    @State private var trackedUnits = 0
    @State private var completedUnits = 0
    @State private var inProgressUnits = 0
    @State private var averageProgress = 0

    @State private var lessons: [LearningLesson] = []
    @State private var units: [LearningUnit] = []
    @State private var selectedLessonId: Int64?
    @State private var selectedUnitDetail: LearningUnitDetail?

    @State private var practiceLevelInput = "N5"
    @State private var practiceExamIdInput = "1"
    @State private var practiceQuestionItemIdInput = ""
    @State private var practiceSelectedAnswerInput = "1"
    @State private var practiceResponseTimeMsInput = ""
    @State private var practiceAttempt: PracticeAttemptSnapshot?
    @State private var practiceSavedAnswers: [PracticeAnswerSnapshot] = []
    @State private var pendingPracticeSubmitAttemptId: Int64?
    @State private var loadingPracticeAttempt = false
    @State private var savingPracticeAnswer = false
    @State private var submittingPracticeAttempt = false
    @State private var practiceMessage: String?
    @State private var practiceMessageIsError = false

    @State private var loadingProfile = false
    @State private var updatingProfile = false
    @State private var requestingAvatarUploadUrl = false
    @State private var confirmingAvatarUpload = false
    @State private var clearingAvatar = false
    @State private var profileSnapshot: UserProfileSnapshot?
    @State private var profileMessage: String?
    @State private var profileDisplayNameInput = ""
    @State private var profileFirstNameInput = ""
    @State private var profileLastNameInput = ""
    @State private var profileLevelInput = ""
    @State private var avatarContentTypeInput = "image/png"
    @State private var avatarFilenameInput = "avatar.png"
    @State private var avatarImageIdInput = ""
    @State private var avatarUploadSession: AvatarUploadSessionSnapshot?

    @State private var selectedContentFeed: ContentFeedSelection = .vocabulary
    @State private var contentLevelInput = "N5"
    @State private var contentSearchInput = ""
    @State private var contentOrderingInput = ""
    @State private var contentPageInput = "1"
    @State private var contentPageSizeInput = "20"
    @State private var loadingContent = false
    @State private var contentMessage: String?
    @State private var contentTotal = 0
    @State private var contentPreview: [String] = []
    @State private var loadingCoursesAvailability = false
    @State private var coursesAvailability: CoursesAvailabilitySnapshot?

    @State private var feedbackMessage: String?

    var body: some View {
        ZStack {
            LinearGradient(
                colors: [AppPalette.bg, Color(red: 0.982, green: 0.956, blue: 0.911)],
                startPoint: .top,
                endPoint: .bottom
            )
            .ignoresSafeArea()

            ScrollView {
                VStack(spacing: 16) {
                    header

                    if isAuthenticated {
                        homeCard
                    } else {
                        authCard
                    }
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 28)
            }
        }
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("JLPT Start")
                .font(.custom("Sora", size: 30).weight(.bold))
                .foregroundStyle(AppPalette.ink)

            Text("Native iOS host + shared KMP domain/store")
                .font(.custom("Manrope", size: 15))
                .foregroundStyle(AppPalette.muted)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var authCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            switch authStep {
            case .login:
                Text("Sign in")
                    .font(.custom("Sora", size: 20).weight(.semibold))
                    .foregroundStyle(AppPalette.ink)

                inputField(title: "Email", text: $email, keyboard: .emailAddress)
                inputField(title: "Password", text: $password, isSecure: true)

                primaryButton(title: "Login", action: login)

                Divider()
                    .overlay(AppPalette.line)
                    .padding(.vertical, 4)

                Text("New account")
                    .font(.custom("Manrope", size: 15).weight(.semibold))
                    .foregroundStyle(AppPalette.ink)

                inputField(title: "Display name", text: $displayName)

                secondaryButton(title: "Register and receive OTP") {
                    authStep = .register
                    register()
                }

            case .register:
                Text("Create account")
                    .font(.custom("Sora", size: 20).weight(.semibold))
                    .foregroundStyle(AppPalette.ink)

                inputField(title: "Email", text: $email, keyboard: .emailAddress)
                inputField(title: "Password", text: $password, isSecure: true)
                inputField(title: "Display name", text: $displayName)

                primaryButton(title: "Register") {
                    register()
                }

                secondaryButton(title: "Back to login") {
                    authStep = .login
                    feedbackMessage = nil
                }

            case .verifyOtp:
                Text("Verify OTP")
                    .font(.custom("Sora", size: 20).weight(.semibold))
                    .foregroundStyle(AppPalette.ink)

                inputField(title: "Email", text: $email, keyboard: .emailAddress)
                inputField(title: "OTP code", text: $otp)

                primaryButton(title: "Verify") {
                    verifyOtp()
                }

                secondaryButton(title: "Back to login") {
                    authStep = .login
                    feedbackMessage = nil
                }
            }

            if let feedbackMessage {
                Text(feedbackMessage)
                    .font(.custom("Manrope", size: 14))
                    .foregroundStyle(AppPalette.error)
            }
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 24)
                .fill(AppPalette.surface)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 24)
                .stroke(AppPalette.line, lineWidth: 1)
        )
        .shadow(color: Color.black.opacity(0.08), radius: 20, y: 12)
    }

    private var homeCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Xin chao, \(profileName)")
                .font(.custom("Sora", size: 22).weight(.bold))
                .foregroundStyle(AppPalette.ink)

            metricRow(label: "Level", value: level)
            metricRow(label: "Streak", value: "\(streak)")
            metricRow(label: "Last study", value: lastStudyDate)

            if let feedbackMessage {
                Text(feedbackMessage)
                    .font(.custom("Manrope", size: 14))
                    .foregroundStyle(AppPalette.error)
            }

            primaryButton(title: "Refresh stats") {
                loadStats()
            }

            secondaryButton(title: "Refresh learning") {
                loadLearningHome()
            }

            if loadingLearningHome {
                ProgressView()
                    .tint(AppPalette.accent)
            }

            learningSummaryView
            lessonsView

            if selectedLessonId != nil {
                unitsView
            }

            if selectedUnitDetail != nil {
                unitDetailView
            }

            practiceSection
            profileSection
            contentSection

            secondaryButton(title: "Logout") {
                logout()
            }
        }
        .padding(18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 24)
                .fill(AppPalette.surface)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 24)
                .stroke(AppPalette.line, lineWidth: 1)
        )
        .shadow(color: Color.black.opacity(0.08), radius: 20, y: 12)
    }

    private var learningSummaryView: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("Learning progress")
                .font(.custom("Sora", size: 18).weight(.semibold))
                .foregroundStyle(AppPalette.ink)

            metricRow(label: "Tracked units", value: "\(trackedUnits)")
            metricRow(label: "Completed", value: "\(completedUnits)")
            metricRow(label: "In progress", value: "\(inProgressUnits)")
            metricRow(label: "Average", value: "\(averageProgress)%")
        }
        .padding(12)
        .background(
            RoundedRectangle(cornerRadius: 16)
                .fill(AppPalette.bg)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(AppPalette.line, lineWidth: 1)
        )
    }

    private var lessonsView: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Lessons")
                .font(.custom("Sora", size: 18).weight(.semibold))
                .foregroundStyle(AppPalette.ink)

            if lessons.isEmpty {
                Text("No lessons available yet.")
                    .font(.custom("Manrope", size: 14))
                    .foregroundStyle(AppPalette.muted)
            } else {
                ForEach(lessons) { lesson in
                    VStack(alignment: .leading, spacing: 6) {
                        Text(lesson.title)
                            .font(.custom("Manrope", size: 15).weight(.semibold))
                            .foregroundStyle(AppPalette.ink)

                        Text("\(lesson.level) • \(lesson.progressPercent)%")
                            .font(.custom("Manrope", size: 13))
                            .foregroundStyle(AppPalette.muted)

                        Text("\(lesson.completedUnits)/\(lesson.totalUnits) units completed")
                            .font(.custom("Manrope", size: 13))
                            .foregroundStyle(AppPalette.muted)

                        Button(action: {
                            loadLessonUnits(lessonId: lesson.id)
                        }) {
                            Text(loadingUnits && selectedLessonId == lesson.id ? "Loading units..." : "Load units")
                                .font(.custom("Manrope", size: 13).weight(.semibold))
                                .foregroundStyle(AppPalette.ink)
                                .frame(maxWidth: .infinity)
                                .frame(height: 40)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 999)
                                        .stroke(AppPalette.line, lineWidth: 1)
                                )
                        }
                        .disabled(loadingUnits)
                    }
                    .padding(12)
                    .background(
                        RoundedRectangle(cornerRadius: 14)
                            .fill(AppPalette.bg)
                    )
                    .overlay(
                        RoundedRectangle(cornerRadius: 14)
                            .stroke(AppPalette.line, lineWidth: 1)
                    )
                }
            }
        }
    }

    private var unitsView: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Units")
                .font(.custom("Sora", size: 18).weight(.semibold))
                .foregroundStyle(AppPalette.ink)

            if loadingUnits {
                ProgressView()
                    .tint(AppPalette.accent)
            }

            if units.isEmpty, !loadingUnits {
                Text("No units loaded for this lesson.")
                    .font(.custom("Manrope", size: 14))
                    .foregroundStyle(AppPalette.muted)
            } else {
                ForEach(units) { unit in
                    VStack(alignment: .leading, spacing: 6) {
                        Text(unit.title)
                            .font(.custom("Manrope", size: 15).weight(.semibold))
                            .foregroundStyle(AppPalette.ink)

                        Text("\(unit.type) • \(unit.status)")
                            .font(.custom("Manrope", size: 13))
                            .foregroundStyle(AppPalette.muted)

                        Button(action: {
                            loadUnitDetail(unitId: unit.id, unitTypeRaw: unit.type)
                        }) {
                            Text(loadingUnitDetail ? "Loading unit..." : "Open unit")
                                .font(.custom("Manrope", size: 13).weight(.semibold))
                                .foregroundStyle(AppPalette.ink)
                                .frame(maxWidth: .infinity)
                                .frame(height: 40)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 999)
                                        .stroke(AppPalette.line, lineWidth: 1)
                                )
                        }
                        .disabled(loadingUnitDetail)
                    }
                    .padding(12)
                    .background(
                        RoundedRectangle(cornerRadius: 14)
                            .fill(AppPalette.bg)
                    )
                    .overlay(
                        RoundedRectangle(cornerRadius: 14)
                            .stroke(AppPalette.line, lineWidth: 1)
                    )
                }
            }
        }
    }

    private var unitDetailView: some View {
        Group {
            if let detail = selectedUnitDetail {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Unit detail")
                        .font(.custom("Sora", size: 18).weight(.semibold))
                        .foregroundStyle(AppPalette.ink)

                    Text(detail.title)
                        .font(.custom("Manrope", size: 15).weight(.semibold))
                        .foregroundStyle(AppPalette.ink)

                    Text("Type: \(detail.type)")
                        .font(.custom("Manrope", size: 13))
                        .foregroundStyle(AppPalette.muted)

                    Text("Items: \(detail.items.count)")
                        .font(.custom("Manrope", size: 13))
                        .foregroundStyle(AppPalette.muted)

                    ForEach(Array(detail.items.prefix(3))) { item in
                        VStack(alignment: .leading, spacing: 4) {
                            Text(item.title)
                                .font(.custom("Manrope", size: 14).weight(.semibold))
                                .foregroundStyle(AppPalette.ink)

                            Text(item.prompt)
                                .font(.custom("Manrope", size: 13))
                                .foregroundStyle(AppPalette.muted)

                            if let answer = item.answer {
                                Text("Answer: \(answer)")
                                    .font(.custom("Manrope", size: 13))
                                    .foregroundStyle(AppPalette.ink)
                            }

                            if let meaning = item.meaning {
                                Text("Meaning: \(meaning)")
                                    .font(.custom("Manrope", size: 13))
                                    .foregroundStyle(AppPalette.muted)
                            }
                        }
                        .padding(10)
                        .background(
                            RoundedRectangle(cornerRadius: 12)
                                .fill(AppPalette.bg)
                        )
                        .overlay(
                            RoundedRectangle(cornerRadius: 12)
                                .stroke(AppPalette.line, lineWidth: 1)
                        )
                    }

                    if savingProgress {
                        ProgressView()
                            .tint(AppPalette.accent)
                    }

                    HStack(spacing: 8) {
                        progressButton(title: "Mark In Progress") {
                            markInProgress(unitId: detail.unitId)
                        }

                        progressButton(title: "Mark Completed") {
                            markCompleted(unitId: detail.unitId)
                        }
                    }

                    Button(action: {
                        selectedUnitDetail = nil
                    }) {
                        Text("Back to units")
                            .font(.custom("Manrope", size: 13).weight(.semibold))
                            .foregroundStyle(AppPalette.ink)
                            .frame(maxWidth: .infinity)
                            .frame(height: 40)
                            .overlay(
                                RoundedRectangle(cornerRadius: 999)
                                    .stroke(AppPalette.line, lineWidth: 1)
                            )
                    }
                }
            }
        }
    }

    private var practiceSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Practice attempts")
                .font(.custom("Sora", size: 18).weight(.semibold))
                .foregroundStyle(AppPalette.ink)

            inputField(title: "Level (N1..N5)", text: $practiceLevelInput)
            inputField(title: "Exam ID", text: $practiceExamIdInput, keyboard: .numberPad)

            Button(action: {
                createOrResumePracticeAttempt()
            }) {
                Text(loadingPracticeAttempt ? "Loading attempt..." : "Create / Resume attempt")
                    .font(.custom("Manrope", size: 13).weight(.semibold))
                    .foregroundStyle(AppPalette.ink)
                    .frame(maxWidth: .infinity)
                    .frame(height: 40)
                    .overlay(
                        RoundedRectangle(cornerRadius: 999)
                            .stroke(AppPalette.line, lineWidth: 1)
                    )
            }
            .disabled(loadingPracticeAttempt)

            if let practiceAttempt {
                metricRow(label: "Attempt ID", value: "\(practiceAttempt.id)")
                metricRow(label: "Status", value: practiceAttempt.status)

                if let score = practiceAttempt.score {
                    metricRow(label: "Submitted score", value: "\(score)")
                }
                metricRow(
                    label: "Answered",
                    value: "\(practiceAttempt.answeredItems)/\(practiceAttempt.totalItems)"
                )

                inputField(
                    title: "Question Item ID",
                    text: $practiceQuestionItemIdInput,
                    keyboard: .numberPad
                )
                inputField(
                    title: "Selected answer index",
                    text: $practiceSelectedAnswerInput,
                    keyboard: .numberPad
                )
                inputField(
                    title: "Response time ms (optional)",
                    text: $practiceResponseTimeMsInput,
                    keyboard: .numberPad
                )

                Button(action: {
                    savePracticeAnswer()
                }) {
                    Text(savingPracticeAnswer ? "Saving answer..." : "Save answer")
                        .font(.custom("Manrope", size: 13).weight(.semibold))
                        .foregroundStyle(AppPalette.ink)
                        .frame(maxWidth: .infinity)
                        .frame(height: 40)
                        .overlay(
                            RoundedRectangle(cornerRadius: 999)
                                .stroke(AppPalette.line, lineWidth: 1)
                        )
                }
                .disabled(savingPracticeAnswer)

                Button(action: {
                    pendingPracticeSubmitAttemptId = practiceAttempt.id
                    practiceMessage = nil
                    practiceMessageIsError = false
                }) {
                    Text(submittingPracticeAttempt ? "Submitting..." : "Request submit")
                        .font(.custom("Manrope", size: 13).weight(.semibold))
                        .foregroundStyle(AppPalette.ink)
                        .frame(maxWidth: .infinity)
                        .frame(height: 40)
                        .overlay(
                            RoundedRectangle(cornerRadius: 999)
                                .stroke(AppPalette.line, lineWidth: 1)
                        )
                }
                .disabled(submittingPracticeAttempt)
            }

            if let pendingPracticeSubmitAttemptId {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Confirm submit attempt #\(pendingPracticeSubmitAttemptId)?")
                        .font(.custom("Manrope", size: 14).weight(.semibold))
                        .foregroundStyle(AppPalette.ink)

                    HStack(spacing: 8) {
                        Button(action: {
                            confirmPracticeSubmit(attemptId: pendingPracticeSubmitAttemptId)
                        }) {
                            Text(submittingPracticeAttempt ? "Submitting..." : "Confirm")
                                .font(.custom("Manrope", size: 13).weight(.semibold))
                                .foregroundStyle(AppPalette.ink)
                                .frame(maxWidth: .infinity)
                                .frame(height: 40)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 999)
                                        .stroke(AppPalette.line, lineWidth: 1)
                                )
                        }
                        .disabled(submittingPracticeAttempt)

                        Button(action: {
                            self.pendingPracticeSubmitAttemptId = nil
                        }) {
                            Text("Cancel")
                                .font(.custom("Manrope", size: 13).weight(.semibold))
                                .foregroundStyle(AppPalette.ink)
                                .frame(maxWidth: .infinity)
                                .frame(height: 40)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 999)
                                        .stroke(AppPalette.line, lineWidth: 1)
                                )
                        }
                        .disabled(submittingPracticeAttempt)
                    }
                }
                .padding(10)
                .background(
                    RoundedRectangle(cornerRadius: 12)
                        .fill(AppPalette.bg)
                )
                .overlay(
                    RoundedRectangle(cornerRadius: 12)
                        .stroke(AppPalette.line, lineWidth: 1)
                )
            }

            if !practiceSavedAnswers.isEmpty {
                Text("Saved answers: \(practiceSavedAnswers.count)")
                    .font(.custom("Manrope", size: 13))
                    .foregroundStyle(AppPalette.muted)
            }

            if let practiceMessage {
                Text(practiceMessage)
                    .font(.custom("Manrope", size: 14))
                    .foregroundStyle(practiceMessageIsError ? AppPalette.error : AppPalette.muted)
            }
        }
        .padding(12)
        .background(
            RoundedRectangle(cornerRadius: 16)
                .fill(AppPalette.bg)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(AppPalette.line, lineWidth: 1)
        )
    }

    private var profileSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Profile & Avatar")
                .font(.custom("Sora", size: 18).weight(.semibold))
                .foregroundStyle(AppPalette.ink)

            if loadingProfile {
                ProgressView()
                    .tint(AppPalette.accent)
            } else if let profileSnapshot {
                metricRow(label: "Email", value: profileSnapshot.email)
                metricRow(label: "Avatar", value: profileSnapshot.avatar ?? "-")
                metricRow(label: "Avatar ID", value: profileSnapshot.avatarImageId ?? "-")
            }

            Button(action: {
                loadProfile()
            }) {
                Text(loadingProfile ? "Refreshing profile..." : "Refresh profile")
                    .font(.custom("Manrope", size: 13).weight(.semibold))
                    .foregroundStyle(AppPalette.ink)
                    .frame(maxWidth: .infinity)
                    .frame(height: 40)
                    .overlay(
                        RoundedRectangle(cornerRadius: 999)
                            .stroke(AppPalette.line, lineWidth: 1)
                    )
            }
            .disabled(loadingProfile)

            inputField(title: "Display name", text: $profileDisplayNameInput)
            inputField(title: "First name", text: $profileFirstNameInput)
            inputField(title: "Last name", text: $profileLastNameInput)
            inputField(title: "Level (N1..N6)", text: $profileLevelInput)

            Button(action: {
                updateProfile()
            }) {
                Text(updatingProfile ? "Updating profile..." : "Update profile")
                    .font(.custom("Manrope", size: 13).weight(.semibold))
                    .foregroundStyle(AppPalette.ink)
                    .frame(maxWidth: .infinity)
                    .frame(height: 40)
                    .overlay(
                        RoundedRectangle(cornerRadius: 999)
                            .stroke(AppPalette.line, lineWidth: 1)
                    )
            }
            .disabled(updatingProfile)

            Text("Avatar upload URL flow")
                .font(.custom("Manrope", size: 14).weight(.semibold))
                .foregroundStyle(AppPalette.ink)

            inputField(title: "Content type", text: $avatarContentTypeInput)
            inputField(title: "Filename", text: $avatarFilenameInput)

            Button(action: {
                requestAvatarUploadUrl()
            }) {
                Text(requestingAvatarUploadUrl ? "Requesting upload URL..." : "Request upload URL")
                    .font(.custom("Manrope", size: 13).weight(.semibold))
                    .foregroundStyle(AppPalette.ink)
                    .frame(maxWidth: .infinity)
                    .frame(height: 40)
                    .overlay(
                        RoundedRectangle(cornerRadius: 999)
                            .stroke(AppPalette.line, lineWidth: 1)
                    )
            }
            .disabled(requestingAvatarUploadUrl)

            if let avatarUploadSession {
                Text("Upload URL: \(avatarUploadSession.uploadUrl)")
                    .font(.custom("Manrope", size: 12))
                    .foregroundStyle(AppPalette.muted)
                metricRow(label: "Method", value: avatarUploadSession.method)
                metricRow(label: "Max bytes", value: avatarUploadSession.maxBytes.map(String.init) ?? "-")
            }

            inputField(title: "Image ID for confirm", text: $avatarImageIdInput)

            HStack(spacing: 8) {
                Button(action: {
                    confirmAvatarUpload()
                }) {
                    Text(confirmingAvatarUpload ? "Confirming..." : "Confirm avatar")
                        .font(.custom("Manrope", size: 13).weight(.semibold))
                        .foregroundStyle(AppPalette.ink)
                        .frame(maxWidth: .infinity)
                        .frame(height: 40)
                        .overlay(
                            RoundedRectangle(cornerRadius: 999)
                                .stroke(AppPalette.line, lineWidth: 1)
                        )
                }
                .disabled(confirmingAvatarUpload)

                Button(action: {
                    clearAvatar()
                }) {
                    Text(clearingAvatar ? "Clearing..." : "Clear avatar")
                        .font(.custom("Manrope", size: 13).weight(.semibold))
                        .foregroundStyle(AppPalette.ink)
                        .frame(maxWidth: .infinity)
                        .frame(height: 40)
                        .overlay(
                            RoundedRectangle(cornerRadius: 999)
                                .stroke(AppPalette.line, lineWidth: 1)
                        )
                }
                .disabled(clearingAvatar)
            }

            if let profileMessage {
                Text(profileMessage)
                    .font(.custom("Manrope", size: 14))
                    .foregroundStyle(AppPalette.muted)
            }
        }
        .padding(12)
        .background(
            RoundedRectangle(cornerRadius: 16)
                .fill(AppPalette.bg)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(AppPalette.line, lineWidth: 1)
        )
    }

    private var contentSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Content APIs")
                .font(.custom("Sora", size: 18).weight(.semibold))
                .foregroundStyle(AppPalette.ink)

            HStack(spacing: 8) {
                contentFeedButton(title: ContentFeedSelection.vocabulary.rawValue, feed: .vocabulary)
                contentFeedButton(title: ContentFeedSelection.grammar.rawValue, feed: .grammar)
                contentFeedButton(title: ContentFeedSelection.kanji.rawValue, feed: .kanji)
                contentFeedButton(title: ContentFeedSelection.example.rawValue, feed: .example)
            }

            inputField(title: "Level (N1..N6, ignored for examples)", text: $contentLevelInput)
            inputField(title: "Search", text: $contentSearchInput)
            inputField(title: "Ordering", text: $contentOrderingInput)

            HStack(spacing: 8) {
                inputField(title: "Page", text: $contentPageInput, keyboard: .numberPad)
                inputField(title: "Page size", text: $contentPageSizeInput, keyboard: .numberPad)
            }

            Button(action: {
                loadSelectedContentFeed()
            }) {
                Text(loadingContent ? "Loading content..." : "Load selected feed")
                    .font(.custom("Manrope", size: 13).weight(.semibold))
                    .foregroundStyle(AppPalette.ink)
                    .frame(maxWidth: .infinity)
                    .frame(height: 40)
                    .overlay(
                        RoundedRectangle(cornerRadius: 999)
                            .stroke(AppPalette.line, lineWidth: 1)
                    )
            }
            .disabled(loadingContent)

            metricRow(label: "Total records", value: "\(contentTotal)")

            if contentPreview.isEmpty {
                Text("No content preview.")
                    .font(.custom("Manrope", size: 13))
                    .foregroundStyle(AppPalette.muted)
            } else {
                ForEach(Array(contentPreview.prefix(8)).indices, id: \.self) { index in
                    Text(contentPreview[index])
                        .font(.custom("Manrope", size: 12))
                        .foregroundStyle(AppPalette.ink)
                }
            }

            Button(action: {
                checkCoursesAvailability()
            }) {
                Text(loadingCoursesAvailability ? "Checking courses..." : "Check courses availability")
                    .font(.custom("Manrope", size: 13).weight(.semibold))
                    .foregroundStyle(AppPalette.ink)
                    .frame(maxWidth: .infinity)
                    .frame(height: 40)
                    .overlay(
                        RoundedRectangle(cornerRadius: 999)
                            .stroke(AppPalette.line, lineWidth: 1)
                    )
            }
            .disabled(loadingCoursesAvailability)

            if let coursesAvailability {
                metricRow(label: "Courses status", value: coursesAvailability.status)
                metricRow(label: "Courses code", value: coursesAvailability.code.map(String.init) ?? "-")
                Text(coursesAvailability.message)
                    .font(.custom("Manrope", size: 13))
                    .foregroundStyle(AppPalette.muted)
            }

            if let contentMessage {
                Text(contentMessage)
                    .font(.custom("Manrope", size: 14))
                    .foregroundStyle(AppPalette.muted)
            }
        }
        .padding(12)
        .background(
            RoundedRectangle(cornerRadius: 16)
                .fill(AppPalette.bg)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(AppPalette.line, lineWidth: 1)
        )
    }

    private func contentFeedButton(title: String, feed: ContentFeedSelection) -> some View {
        Button(action: {
            selectedContentFeed = feed
        }) {
            Text(title)
                .font(.custom("Manrope", size: 11).weight(.semibold))
                .foregroundStyle(selectedContentFeed == feed ? AppPalette.accentStrong : AppPalette.ink)
                .frame(maxWidth: .infinity)
                .frame(height: 36)
                .overlay(
                    RoundedRectangle(cornerRadius: 999)
                        .stroke(AppPalette.line, lineWidth: 1)
                )
        }
    }

    private func progressButton(title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.custom("Manrope", size: 12).weight(.semibold))
                .foregroundStyle(AppPalette.ink)
                .frame(maxWidth: .infinity)
                .frame(height: 40)
                .overlay(
                    RoundedRectangle(cornerRadius: 999)
                        .stroke(AppPalette.line, lineWidth: 1)
                )
        }
        .disabled(savingProgress)
    }

    private func metricRow(label: String, value: String) -> some View {
        HStack {
            Text(label)
                .font(.custom("Manrope", size: 14).weight(.semibold))
                .foregroundStyle(AppPalette.muted)

            Spacer()

            Text(value)
                .font(.custom("Manrope", size: 14))
                .foregroundStyle(AppPalette.ink)
        }
    }

    private func inputField(
        title: String,
        text: Binding<String>,
        isSecure: Bool = false,
        keyboard: UIKeyboardType = .default
    ) -> some View {
        Group {
            if isSecure {
                SecureField(title, text: text)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled(true)
            } else {
                TextField(title, text: text)
                    .keyboardType(keyboard)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled(true)
            }
        }
        .font(.custom("Manrope", size: 14))
        .padding(.horizontal, 12)
        .padding(.vertical, 12)
        .background(AppPalette.surface)
        .overlay(
            RoundedRectangle(cornerRadius: 12)
                .stroke(AppPalette.line, lineWidth: 1)
        )
    }

    private func primaryButton(title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            ZStack {
                RoundedRectangle(cornerRadius: 999)
                    .fill(LinearGradient(colors: [AppPalette.accent, AppPalette.accentStrong], startPoint: .leading, endPoint: .trailing))
                    .frame(height: 48)

                if loading {
                    ProgressView()
                        .tint(.white)
                } else {
                    Text(title)
                        .font(.custom("Manrope", size: 15).weight(.semibold))
                        .foregroundStyle(.white)
                }
            }
        }
        .disabled(loading)
    }

    private func secondaryButton(title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.custom("Manrope", size: 14).weight(.semibold))
                .foregroundStyle(AppPalette.ink)
                .frame(maxWidth: .infinity)
                .frame(height: 44)
                .overlay(
                    RoundedRectangle(cornerRadius: 999)
                        .stroke(AppPalette.line, lineWidth: 1)
                )
        }
        .disabled(loading)
    }

    private func register() {
        loading = true
        feedbackMessage = nil

        bridge.register(email: email, password: password, displayName: displayName) { ok, message in
            DispatchQueue.main.async {
                loading = false
                if ok.boolValue {
                    authStep = .verifyOtp
                    feedbackMessage = "Verification code sent to your email."
                } else {
                    feedbackMessage = message
                }
            }
        }
    }

    private func verifyOtp() {
        loading = true
        feedbackMessage = nil

        bridge.verifyOtp(email: email, otp: otp) { ok, message in
            DispatchQueue.main.async {
                loading = false
                if ok.boolValue {
                    authStep = .login
                    feedbackMessage = "Account verified. Please login."
                } else {
                    feedbackMessage = message
                }
            }
        }
    }

    private func login() {
        loading = true
        feedbackMessage = nil

        bridge.login(email: email, password: password) { ok, message in
            DispatchQueue.main.async {
                if ok.boolValue {
                    isAuthenticated = true
                    profileName = message
                    loadStats()
                    loadProfile()
                    loadLearningHome()
                } else {
                    loading = false
                    feedbackMessage = message
                }
            }
        }
    }

    private func loadStats() {
        loading = true
        feedbackMessage = nil

        bridge.fetchUserStats { ok, levelValue, streakValue, lastStudyValue, displayNameValue, errorMessage in
            DispatchQueue.main.async {
                loading = false
                if ok.boolValue {
                    level = levelValue
                    streak = Int(truncating: streakValue)
                    lastStudyDate = lastStudyValue.isEmpty ? "-" : lastStudyValue
                    profileName = displayNameValue.isEmpty ? profileName : displayNameValue
                } else {
                    feedbackMessage = errorMessage
                }
            }
        }
    }

    private func loadProfile() {
        loadingProfile = true
        profileMessage = nil

        bridge.fetchUserProfile { ok, profileJson, errorMessage in
            DispatchQueue.main.async {
                loadingProfile = false
                if ok.boolValue {
                    if let decoded = decodeUserProfile(from: profileJson) {
                        profileSnapshot = decoded
                        profileDisplayNameInput = decoded.displayName
                        profileFirstNameInput = decoded.firstName
                        profileLastNameInput = decoded.lastName
                        profileLevelInput = decoded.level
                        avatarImageIdInput = decoded.avatarImageId ?? ""
                        profileName = decoded.displayName.isEmpty ? profileName : decoded.displayName
                        profileMessage = "Profile loaded."
                    } else {
                        profileMessage = "Unable to decode profile payload."
                    }
                } else {
                    profileMessage = errorMessage
                }
            }
        }
    }

    private func updateProfile() {
        updatingProfile = true
        profileMessage = nil

        bridge.updateUserProfile(
            displayName: normalizeOptional(profileDisplayNameInput),
            firstName: normalizeOptional(profileFirstNameInput),
            lastName: normalizeOptional(profileLastNameInput),
            level: normalizeOptional(profileLevelInput)
        ) { ok, profileJson, errorMessage in
            DispatchQueue.main.async {
                updatingProfile = false
                if ok.boolValue {
                    if let decoded = decodeUserProfile(from: profileJson) {
                        profileSnapshot = decoded
                        profileDisplayNameInput = decoded.displayName
                        profileFirstNameInput = decoded.firstName
                        profileLastNameInput = decoded.lastName
                        profileLevelInput = decoded.level
                        avatarImageIdInput = decoded.avatarImageId ?? ""
                        profileName = decoded.displayName.isEmpty ? profileName : decoded.displayName
                        profileMessage = "Profile updated."
                    } else {
                        profileMessage = "Unable to decode updated profile payload."
                    }
                } else {
                    profileMessage = errorMessage
                }
            }
        }
    }

    private func requestAvatarUploadUrl() {
        requestingAvatarUploadUrl = true
        profileMessage = nil

        bridge.requestAvatarUploadUrl(
            contentType: normalizeOptional(avatarContentTypeInput),
            filename: normalizeOptional(avatarFilenameInput)
        ) { ok, payloadJson, errorMessage in
            DispatchQueue.main.async {
                requestingAvatarUploadUrl = false
                if ok.boolValue {
                    if let session = decodeAvatarUploadSession(from: payloadJson) {
                        avatarUploadSession = session
                        avatarImageIdInput = session.imageId
                        profileMessage = "Upload URL generated. Upload file bytes then confirm."
                    } else {
                        profileMessage = "Unable to decode avatar upload session."
                    }
                } else {
                    profileMessage = errorMessage
                }
            }
        }
    }

    private func confirmAvatarUpload() {
        let imageId = avatarImageIdInput.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !imageId.isEmpty else {
            profileMessage = "Image ID is required."
            return
        }

        confirmingAvatarUpload = true
        profileMessage = nil

        bridge.confirmAvatarUpload(imageId: imageId) { ok, payloadJson, errorMessage in
            DispatchQueue.main.async {
                confirmingAvatarUpload = false
                if ok.boolValue {
                    if let info = decodeAvatarInfo(from: payloadJson) {
                        profileSnapshot = profileSnapshot.map {
                            UserProfileSnapshot(
                                id: $0.id,
                                email: $0.email,
                                displayName: $0.displayName,
                                avatar: info.avatar,
                                avatarImageId: info.avatarImageId,
                                firstName: $0.firstName,
                                lastName: $0.lastName,
                                role: $0.role,
                                loginMethod: $0.loginMethod,
                                status: $0.status,
                                level: $0.level,
                                streak: $0.streak,
                                lastStudyDate: $0.lastStudyDate,
                                dateJoined: $0.dateJoined
                            )
                        }
                        avatarImageIdInput = info.avatarImageId ?? ""
                        profileMessage = "Avatar confirmed."
                    } else {
                        profileMessage = "Unable to decode avatar confirm payload."
                    }
                } else {
                    profileMessage = errorMessage
                }
            }
        }
    }

    private func clearAvatar() {
        clearingAvatar = true
        profileMessage = nil

        bridge.clearAvatar { ok, message in
            DispatchQueue.main.async {
                clearingAvatar = false
                if ok.boolValue {
                    profileSnapshot = profileSnapshot.map {
                        UserProfileSnapshot(
                            id: $0.id,
                            email: $0.email,
                            displayName: $0.displayName,
                            avatar: nil,
                            avatarImageId: nil,
                            firstName: $0.firstName,
                            lastName: $0.lastName,
                            role: $0.role,
                            loginMethod: $0.loginMethod,
                            status: $0.status,
                            level: $0.level,
                            streak: $0.streak,
                            lastStudyDate: $0.lastStudyDate,
                            dateJoined: $0.dateJoined
                        )
                    }
                    avatarImageIdInput = ""
                    profileMessage = "Avatar cleared."
                } else {
                    profileMessage = message
                }
            }
        }
    }

    private func loadSelectedContentFeed() {
        guard let page = Int32(contentPageInput.trimmingCharacters(in: .whitespacesAndNewlines)), page > 0 else {
            contentMessage = "Page must be a positive number."
            return
        }
        guard let pageSize = Int32(contentPageSizeInput.trimmingCharacters(in: .whitespacesAndNewlines)), pageSize > 0 else {
            contentMessage = "Page size must be a positive number."
            return
        }

        loadingContent = true
        contentMessage = nil
        let levelRaw = normalizeOptional(contentLevelInput)
        let search = normalizeOptional(contentSearchInput)
        let ordering = normalizeOptional(contentOrderingInput)

        switch selectedContentFeed {
        case .vocabulary:
            bridge.fetchVocabulary(
                levelRaw: levelRaw,
                search: search,
                ordering: ordering,
                page: page,
                pageSize: pageSize
            ) { ok, payloadJson, errorMessage in
                DispatchQueue.main.async {
                    loadingContent = false
                    if ok.boolValue, let page = decodeVocabularyPage(from: payloadJson) {
                        contentTotal = page.total
                        contentPreview = page.items.prefix(8).map { item in
                            "\(item.word) • \(item.meaning ?? "-") • \(item.level)"
                        }
                        contentMessage = "Vocabulary loaded."
                    } else {
                        contentPreview = []
                        contentMessage = errorMessage
                    }
                }
            }

        case .grammar:
            bridge.fetchGrammar(
                levelRaw: levelRaw,
                search: search,
                ordering: ordering,
                page: page,
                pageSize: pageSize
            ) { ok, payloadJson, errorMessage in
                DispatchQueue.main.async {
                    loadingContent = false
                    if ok.boolValue, let page = decodeGrammarPage(from: payloadJson) {
                        contentTotal = page.total
                        contentPreview = page.items.prefix(8).map { item in
                            "\(item.title) • \(item.meaning ?? "-") • \(item.level)"
                        }
                        contentMessage = "Grammar loaded."
                    } else {
                        contentPreview = []
                        contentMessage = errorMessage
                    }
                }
            }

        case .kanji:
            bridge.fetchKanjis(
                levelRaw: levelRaw,
                search: search,
                ordering: ordering,
                page: page,
                pageSize: pageSize
            ) { ok, payloadJson, errorMessage in
                DispatchQueue.main.async {
                    loadingContent = false
                    if ok.boolValue, let page = decodeKanjiPage(from: payloadJson) {
                        contentTotal = page.total
                        contentPreview = page.items.prefix(8).map { item in
                            "\(item.symbol) • \(item.meaning ?? "-") • \(item.level)"
                        }
                        contentMessage = "Kanjis loaded."
                    } else {
                        contentPreview = []
                        contentMessage = errorMessage
                    }
                }
            }

        case .example:
            bridge.fetchExamples(
                search: search,
                ordering: ordering,
                page: page,
                pageSize: pageSize
            ) { ok, payloadJson, errorMessage in
                DispatchQueue.main.async {
                    loadingContent = false
                    if ok.boolValue, let page = decodeExamplePage(from: payloadJson) {
                        contentTotal = page.total
                        contentPreview = page.items.prefix(8).map { item in
                            "\(item.content) • \(item.meaning ?? "-")"
                        }
                        contentMessage = "Examples loaded."
                    } else {
                        contentPreview = []
                        contentMessage = errorMessage
                    }
                }
            }
        }
    }

    private func checkCoursesAvailability() {
        loadingCoursesAvailability = true

        bridge.fetchCoursesAvailability { ok, payloadJson, errorMessage in
            DispatchQueue.main.async {
                loadingCoursesAvailability = false
                if ok.boolValue, let decoded = decodeCoursesAvailability(from: payloadJson) {
                    coursesAvailability = decoded
                } else {
                    contentMessage = errorMessage
                }
            }
        }
    }

    private func loadLearningHome() {
        loadingLearningHome = true

        bridge.fetchLearningHome { ok, totalTrackedValue, completedValue, inProgressValue, averageValue, lessonsJson, errorMessage in
            DispatchQueue.main.async {
                loadingLearningHome = false
                if ok.boolValue {
                    trackedUnits = Int(truncating: totalTrackedValue)
                    completedUnits = Int(truncating: completedValue)
                    inProgressUnits = Int(truncating: inProgressValue)
                    averageProgress = Int(truncating: averageValue)
                    lessons = decodeLessons(from: lessonsJson)
                    if !errorMessage.isEmpty {
                        feedbackMessage = errorMessage
                    }
                } else {
                    feedbackMessage = errorMessage
                }
            }
        }
    }

    private func loadLessonUnits(lessonId: Int64) {
        loadingUnits = true
        selectedLessonId = lessonId
        selectedUnitDetail = nil

        bridge.fetchLessonUnits(lessonId: lessonId) { ok, unitsJson, errorMessage in
            DispatchQueue.main.async {
                loadingUnits = false
                if ok.boolValue {
                    units = decodeUnits(from: unitsJson)
                } else {
                    feedbackMessage = errorMessage
                }
            }
        }
    }

    private func loadUnitDetail(unitId: Int64, unitTypeRaw: String) {
        loadingUnitDetail = true

        bridge.fetchUnitDetail(unitId: unitId, unitTypeRaw: unitTypeRaw) { ok, unitJson, errorMessage in
            DispatchQueue.main.async {
                loadingUnitDetail = false
                if ok.boolValue {
                    selectedUnitDetail = decodeUnitDetail(from: unitJson)
                } else {
                    feedbackMessage = errorMessage
                }
            }
        }
    }

    private func markInProgress(unitId: Int64) {
        savingProgress = true

        bridge.markLearningProgressInProgress(unitId: unitId) { ok, message, _ in
            DispatchQueue.main.async {
                savingProgress = false
                feedbackMessage = message
                if ok.boolValue {
                    loadLearningHome()
                }
            }
        }
    }

    private func markCompleted(unitId: Int64) {
        savingProgress = true

        bridge.markLearningProgressCompleted(unitId: unitId, score: 100) { ok, message, _ in
            DispatchQueue.main.async {
                savingProgress = false
                feedbackMessage = message
                if ok.boolValue {
                    loadLearningHome()
                }
            }
        }
    }

    private func createOrResumePracticeAttempt() {
        let normalizedLevel = practiceLevelInput
            .trimmingCharacters(in: .whitespacesAndNewlines)
            .uppercased()
        let validLevels = Set(["N1", "N2", "N3", "N4", "N5"])

        guard validLevels.contains(normalizedLevel) else {
            practiceMessage = "Level must be one of N1..N5."
            practiceMessageIsError = true
            return
        }

        guard let examId = Int64(practiceExamIdInput.trimmingCharacters(in: .whitespacesAndNewlines)) else {
            practiceMessage = "Exam ID must be a number."
            practiceMessageIsError = true
            return
        }

        loadingPracticeAttempt = true
        practiceMessage = nil
        practiceMessageIsError = false
        pendingPracticeSubmitAttemptId = nil
        practiceLevelInput = normalizedLevel

        bridge.createOrResumePracticeAttempt(level: normalizedLevel, examId: examId, resume: true) { ok, attemptJson, errorMessage in
            DispatchQueue.main.async {
                loadingPracticeAttempt = false
                if ok.boolValue {
                    practiceAttempt = decodePracticeAttempt(from: attemptJson)
                    practiceSavedAnswers = []
                    if let practiceAttempt {
                        practiceMessage = "Attempt #\(practiceAttempt.id) ready."
                        practiceMessageIsError = false
                    } else {
                        practiceMessage = "Unable to decode practice attempt payload."
                        practiceMessageIsError = true
                    }
                } else {
                    practiceMessage = errorMessage
                    practiceMessageIsError = true
                }
            }
        }
    }

    private func savePracticeAnswer() {
        guard let practiceAttempt else {
            practiceMessage = "Create or resume an attempt first."
            practiceMessageIsError = true
            return
        }

        guard let questionItemId = Int64(practiceQuestionItemIdInput.trimmingCharacters(in: .whitespacesAndNewlines)) else {
            practiceMessage = "Question Item ID must be a number."
            practiceMessageIsError = true
            return
        }

        guard let selectedAnswer = Int32(practiceSelectedAnswerInput.trimmingCharacters(in: .whitespacesAndNewlines)) else {
            practiceMessage = "Selected answer must be a number."
            practiceMessageIsError = true
            return
        }

        let responseTimeRaw = practiceResponseTimeMsInput.trimmingCharacters(in: .whitespacesAndNewlines)
        let responseTimeMs: Int64
        if responseTimeRaw.isEmpty {
            responseTimeMs = -1
        } else if let parsed = Int64(responseTimeRaw), parsed >= 0 {
            responseTimeMs = parsed
        } else {
            practiceMessage = "Response time must be empty or a non-negative number."
            practiceMessageIsError = true
            return
        }

        savingPracticeAnswer = true
        practiceMessage = nil
        practiceMessageIsError = false

        bridge.savePracticeAnswer(
            attemptId: practiceAttempt.id,
            questionItemId: questionItemId,
            selectedAnswer: selectedAnswer,
            responseTimeMs: responseTimeMs
        ) { ok, answersJson, errorMessage in
            DispatchQueue.main.async {
                savingPracticeAnswer = false
                if ok.boolValue {
                    practiceSavedAnswers = decodePracticeAnswers(from: answersJson)
                    practiceMessage = "Answer saved."
                    practiceMessageIsError = false
                } else {
                    practiceMessage = errorMessage
                    practiceMessageIsError = true
                }
            }
        }
    }

    private func confirmPracticeSubmit(attemptId: Int64) {
        submittingPracticeAttempt = true
        practiceMessage = nil
        practiceMessageIsError = false
        pendingPracticeSubmitAttemptId = nil

        bridge.submitPracticeAttempt(attemptId: attemptId) { ok, attemptJson, errorMessage in
            DispatchQueue.main.async {
                submittingPracticeAttempt = false
                if ok.boolValue {
                    practiceAttempt = decodePracticeAttempt(from: attemptJson)
                    practiceMessage = "Attempt #\(attemptId) submitted."
                    practiceMessageIsError = false
                } else {
                    practiceMessage = errorMessage
                    practiceMessageIsError = true
                }
            }
        }
    }

    private func logout() {
        loading = true
        feedbackMessage = nil

        bridge.logout { ok, message in
            DispatchQueue.main.async {
                loading = false
                if ok.boolValue {
                    isAuthenticated = false
                    authStep = .login
                    password = ""
                    otp = ""
                    level = "-"
                    streak = 0
                    lastStudyDate = "-"
                    trackedUnits = 0
                    completedUnits = 0
                    inProgressUnits = 0
                    averageProgress = 0
                    lessons = []
                    units = []
                    selectedLessonId = nil
                    selectedUnitDetail = nil
                    practiceAttempt = nil
                    practiceSavedAnswers = []
                    pendingPracticeSubmitAttemptId = nil
                    loadingPracticeAttempt = false
                    savingPracticeAnswer = false
                    submittingPracticeAttempt = false
                    practiceLevelInput = "N5"
                    practiceExamIdInput = "1"
                    practiceQuestionItemIdInput = ""
                    practiceSelectedAnswerInput = "1"
                    practiceResponseTimeMsInput = ""
                    practiceMessage = nil
                    practiceMessageIsError = false
                    loadingProfile = false
                    updatingProfile = false
                    requestingAvatarUploadUrl = false
                    confirmingAvatarUpload = false
                    clearingAvatar = false
                    profileSnapshot = nil
                    profileMessage = nil
                    profileDisplayNameInput = ""
                    profileFirstNameInput = ""
                    profileLastNameInput = ""
                    profileLevelInput = ""
                    avatarContentTypeInput = "image/png"
                    avatarFilenameInput = "avatar.png"
                    avatarImageIdInput = ""
                    avatarUploadSession = nil
                    selectedContentFeed = .vocabulary
                    contentLevelInput = "N5"
                    contentSearchInput = ""
                    contentOrderingInput = ""
                    contentPageInput = "1"
                    contentPageSizeInput = "20"
                    loadingContent = false
                    contentMessage = nil
                    contentTotal = 0
                    contentPreview = []
                    loadingCoursesAvailability = false
                    coursesAvailability = nil
                } else {
                    feedbackMessage = message
                }
            }
        }
    }

    private func decodeLessons(from raw: String) -> [LearningLesson] {
        guard let data = raw.data(using: .utf8) else { return [] }
        return (try? JSONDecoder().decode([LearningLesson].self, from: data)) ?? []
    }

    private func decodeUnits(from raw: String) -> [LearningUnit] {
        guard let data = raw.data(using: .utf8) else { return [] }
        return (try? JSONDecoder().decode([LearningUnit].self, from: data)) ?? []
    }

    private func decodeUnitDetail(from raw: String) -> LearningUnitDetail? {
        guard let data = raw.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(LearningUnitDetail.self, from: data)
    }

    private func decodePracticeAttempt(from raw: String) -> PracticeAttemptSnapshot? {
        guard let data = raw.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(PracticeAttemptSnapshot.self, from: data)
    }

    private func decodePracticeAnswers(from raw: String) -> [PracticeAnswerSnapshot] {
        guard let data = raw.data(using: .utf8) else { return [] }
        return (try? JSONDecoder().decode([PracticeAnswerSnapshot].self, from: data)) ?? []
    }

    private func decodeUserProfile(from raw: String) -> UserProfileSnapshot? {
        guard let data = raw.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(UserProfileSnapshot.self, from: data)
    }

    private func decodeAvatarUploadSession(from raw: String) -> AvatarUploadSessionSnapshot? {
        guard let data = raw.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(AvatarUploadSessionSnapshot.self, from: data)
    }

    private func decodeAvatarInfo(from raw: String) -> AvatarInfoSnapshot? {
        guard let data = raw.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(AvatarInfoSnapshot.self, from: data)
    }

    private func decodeCoursesAvailability(from raw: String) -> CoursesAvailabilitySnapshot? {
        guard let data = raw.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(CoursesAvailabilitySnapshot.self, from: data)
    }

    private func decodeVocabularyPage(from raw: String) -> ContentPageSnapshot<VocabularyItemSnapshot>? {
        return decodeContentPage(from: raw)
    }

    private func decodeGrammarPage(from raw: String) -> ContentPageSnapshot<GrammarItemSnapshot>? {
        return decodeContentPage(from: raw)
    }

    private func decodeKanjiPage(from raw: String) -> ContentPageSnapshot<KanjiItemSnapshot>? {
        return decodeContentPage(from: raw)
    }

    private func decodeExamplePage(from raw: String) -> ContentPageSnapshot<ExampleItemSnapshot>? {
        return decodeContentPage(from: raw)
    }

    private func decodeContentPage<T: Decodable>(from raw: String) -> ContentPageSnapshot<T>? {
        guard let data = raw.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(ContentPageSnapshot<T>.self, from: data)
    }

    private func normalizeOptional(_ value: String) -> String? {
        let trimmed = value.trimmingCharacters(in: .whitespacesAndNewlines)
        return trimmed.isEmpty ? nil : trimmed
    }
}

#Preview {
    ContentView(bridge: SharedAppBridge())
}
