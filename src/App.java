
public class App {
    public static void main(String[] args) {

        System.out.println("===== CODEHUB DATABASE DEMO =====");

        System.out.println("\n--- CATEGORIES ---");
        Category.displayCategories();

        System.out.println("\n--- JAVA BASICS QUESTIONS ---");
        Question.displayQuestionsByCategory(3);

        System.out.println("\n--- ANSWER CHOICES ---");
        Answer.displayAnswerChoices(11);

        System.out.println("\n--- ANSWER CHECKING ---");

        boolean correct = Answer.checkAnswer(
            11, "A programming language"
        );

        boolean wrong = Answer.checkAnswer(
            11, "An operating system"
        );

        System.out.println("Correct answer: " + correct);
        System.out.println("Wrong answer: " + wrong);
    }
}
