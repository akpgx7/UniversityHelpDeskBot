package university.helpdesk;
import java.util.*;
import java.util.regex.Pattern;
import java.util.regex.Matcher;


public class UniversityHelpDeskBot {
    public static void main(String[] args) {
        Chatbot helpDesk = new Chatbot();
        helpDesk.start();
    }
}

class Chatbot {
    private final PatternMatcher matcher;
    private final RuleBase ruleBase;
    private final ResponseGenerator responseGen;
    private final Scanner scanner;
    private Map<String, String> context;

    public Chatbot() {
        this.matcher = new PatternMatcher();
        this.ruleBase = new RuleBase();
        this.responseGen = new ResponseGenerator();
        this.scanner = new Scanner(System.in);
        this.context = new HashMap<>();
    }

    public void start() {
        System.out.println("Welcome to University Help Desk!");
        System.out.println("Type 'exit' to end the conversation.");
        System.out.println("How can I assist you today?");

        while (true) {
            System.out.print("\nYou: ");
            String input = scanner.nextLine().trim().toLowerCase();
            
            if (input.equals("exit")) {
                System.out.println("Bot: Thank you for using University Help Desk. Goodbye!");
                break;
            }

            String response = processInput(input);
            System.out.println("Bot: " + response);
        }
    }

    private String processInput(String input) {
        try {
            String pattern = matcher.findPattern(input);
            if (pattern == null) {
                return "I'm not sure I understand. Could you please rephrase that?";
            }

            Rule rule = ruleBase.findRule(pattern);
            if (rule == null) {
                return "I don't have information about that yet. Please try asking something else.";
            }

            return responseGen.createResponse(rule, input, context);
        } catch (Exception e) {
            return "I encountered an error. Please try asking something else.";
        }
    }
}

class PatternMatcher {
    private final Map<String, Pattern> patterns;

    public PatternMatcher() {
        patterns = new HashMap<>();
        initializePatterns();
    }

    private void initializePatterns() {
        patterns.put("library_hours", 
            Pattern.compile(".*(library|libraries).*((hour|time|open|close)s?).*"));
        
        patterns.put("password_reset", 
            Pattern.compile(".*(password).*(reset|forgot|change|help).*"));
        
        patterns.put("location", 
            Pattern.compile(".*(where|location|find|building).*(is|are|can).*"));
        
        patterns.put("registration", 
            Pattern.compile(".*(register|sign|enroll|join).*(course|class|subject).*"));
        
        patterns.put("greeting", 
            Pattern.compile("^(hi|hello|hey|greetings).*"));
    }

    public String findPattern(String input) {
        for (Map.Entry<String, Pattern> entry : patterns.entrySet()) {
            if (entry.getValue().matcher(input).matches()) {
                return entry.getKey();
            }
        }
        return null;
    }
}

class Rule {
    String pattern;
    List<String> responses;
    boolean needsContext;

    public Rule(String pattern, List<String> responses, boolean needsContext) {
        this.pattern = pattern;
        this.responses = responses;
        this.needsContext = needsContext;
    }
}

class RuleBase {
    private final Map<String, Rule> rules;

    public RuleBase() {
        rules = new HashMap<>();
        initializeRules();
    }

    private void initializeRules() {
        rules.put("library_hours", new Rule("library_hours",
            Arrays.asList(
                "The main library is open from 8 AM to 10 PM on weekdays, and 10 AM to 6 PM on weekends.",
                "Our library hours are: Weekdays 8 AM - 10 PM, Weekends 10 AM - 6 PM.",
                "The library stays open until 10 PM on weekdays and 6 PM on weekends."
            ), false));

        rules.put("password_reset", new Rule("password_reset",
            Arrays.asList(
                "To reset your password, visit student.portal/reset or the IT Help Desk in Building C. Would you like directions to the IT Help Desk?",
                "You can reset your password online at student.portal/reset or visit the IT Help Desk. Need help finding the IT Help Desk?"
            ), true));

        rules.put("location", new Rule("location",
            Arrays.asList(
                "Most university buildings are marked on our interactive map at map.university.edu. Which building are you looking for?",
                "You can find any building using our campus map at map.university.edu. What specific location do you need?"
            ), true));

        rules.put("registration", new Rule("registration",
            Arrays.asList(
                "Course registration is done through the student portal. The current registration period ends on Friday. Would you like the registration guide?",
                "You can register for courses via the student portal. Registration is open until Friday. Need the step-by-step guide?"
            ), true));

        rules.put("greeting", new Rule("greeting",
            Arrays.asList(
                "Hello! How can I assist you today?",
                "Hi there! What can I help you with?",
                "Greetings! What questions do you have?"
            ), false));
    }

    public Rule findRule(String pattern) {
        return rules.get(pattern);
    }
}

class ResponseGenerator {
    private final Random random;

    public ResponseGenerator() {
        this.random = new Random();
    }

    public String createResponse(Rule rule, String input, Map<String, String> context) {
        String response = rule.responses.get(random.nextInt(rule.responses.size()));

        if (rule.needsContext) {
            context.put("last_topic", rule.pattern);
        }

        return response;
    }
}
