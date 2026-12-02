import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

import org.json.JSONObject;
import org.json.JSONArray;

public class TriviaChallenge {
    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to Trivia Challenge!");

        System.out.print("Enter Team 1 name: ");
        String team1 = scanner.nextLine();

        System.out.print("Enter Team 2 name: ");
        String team2 = scanner.nextLine();

        System.out.print("Enter an even number of questions (2-10): ");
        int amount = Integer.parseInt(scanner.nextLine());

        while (amount < 2 || amount > 10 || amount % 2 != 0) {
            System.out.print("Enter a valid even number: ");
            amount = Integer.parseInt(scanner.nextLine());
        }

        System.out.print("Enter difficulty (easy, medium, hard): ");
        String difficulty = scanner.nextLine();

        while (!difficulty.equals("easy")
                && !difficulty.equals("medium")
                && !difficulty.equals("hard")) {

            System.out.print("Enter a valid difficulty: ");
            difficulty = scanner.nextLine();
        }

        String url = "https://opentdb.com/api.php?amount="
                + amount + "&category=23&difficulty="
                + difficulty + "&type=multiple";

        String jsonData = retrieveData(url);

        if (!jsonData.equals("")) {

            JSONArray questions = parseData(jsonData);

            if (questions.length() > 0) {
                playGame(questions, scanner, team1, team2);
            } else {
                System.out.println("No questions available.");
            }
        }
    }

    public static JSONArray parseData(String jsonData) {

        JSONObject data = new JSONObject(jsonData);

        if (data.getInt("response_code") == 0) {
            return data.getJSONArray("results");
        } else {
            return new JSONArray();
        }
    }

public static void displayQuestion(String question,
                                   String[] answers) {

    System.out.println(question);

    for (int i = 0; i < answers.length; i++) {

        System.out.println((i + 1) + ". " + answers[i]);
    }
}

public static boolean checkAnswer(int userAnswer, int correctPosition) {
    return userAnswer == correctPosition + 1;
}

public static void playGame(JSONArray questions, Scanner scanner, String team1, String team2) {

    int score1 = 0;
    int score2 = 0;
        for (int i = 0; i < questions.length(); i++) {

            JSONObject trivia = questions.getJSONObject(i);

            String question = trivia.getString("question");

            String correctAnswer =
                    trivia.getString("correct_answer");

            JSONArray incorrectAnswers =
                    trivia.getJSONArray("incorrect_answers");

            String[] answers = new String[4];

            int correctPosition = (int) (Math.random() * 4);

            int wrongIndex = 0;

            for (int j = 0; j < answers.length; j++) {

                if (j == correctPosition) {
                    answers[j] = correctAnswer;
                } else {
                    answers[j] =
                            incorrectAnswers.getString(wrongIndex);

                    wrongIndex++;
                }
            }

            System.out.println();

            if (i % 2 == 0) {
                System.out.println(team1 + ", it is your turn!");
            } else {
                System.out.println(team2 + ", it is your turn!");
            }

            System.out.println("Question " + (i + 1));

            displayQuestion(question, answers);

            System.out.print("Enter your answer (1-4): ");

            int userAnswer =
                    Integer.parseInt(scanner.nextLine());

            while (userAnswer < 1 || userAnswer > 4) {

                System.out.print("Enter a valid answer: ");

                userAnswer =
                        Integer.parseInt(scanner.nextLine());
            }

            if (checkAnswer(userAnswer, correctPosition)) {

                System.out.println("Correct! +1 point");

                if (i % 2 == 0) {
                    score1++;
                } else {
                    score2++;
                }

            } else {

                System.out.println("Incorrect!");

                System.out.println("Correct answer: "
                        + correctAnswer);
            }

            System.out.println(team1 + ": " + score1);
            System.out.println(team2 + ": " + score2);
        }

        displayResults(team1, team2, score1, score2);
    }
    public static void displayResults (String team1,
            String team2,
    int score1,
    int score2){

        System.out.println();
        System.out.println("===== FINAL RESULTS =====");

        System.out.println(team1 + ": " + score1);
        System.out.println(team2 + ": " + score2);

        if (score1 > score2) {

            System.out.println("Winner: " + team1);

        } else if (score2 > score1) {

            System.out.println("Winner: " + team2);

        } else {

            System.out.println("It is a tie!");
        }

        System.out.println("Thank you for playing!");
    }

public static String retrieveData(String url) throws Exception {

    HttpClient client = HttpClient.newHttpClient();

    HttpRequest request = HttpRequest.newBuilder(
            URI.create(url)).build();

    HttpResponse<String> response = client.send(
            request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() == 200) {
        return response.body();
    } else {
        System.out.println("Request unsuccessful!");
        return "";
    }
}
}
