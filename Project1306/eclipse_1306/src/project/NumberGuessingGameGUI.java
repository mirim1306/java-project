package project;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.Pattern;
import java.io.File;
import java.io.IOException;

@SuppressWarnings("serial")
public class NumberGuessingGameGUI extends JFrame {
    private String playerName; // 로그인한 플레이어의 아이디
    private long numberToGuess; // 플레이어가 맞춰야 할 숫자
    private int guessCount; // 시도 횟수
    private long minNumber; // 숫자의 최소값
    private long maxNumber; // 숫자의 최대값
    private long startTime; // 게임 시작 시간
    private boolean isTimeLimitMode; // 시간 제한 모드 여부
    private String currentMode; // 현재 선택된 모드
    private String difficultyLevel; // 난이도
    private JTextField inputField; // 숫자를 입력받는 텍스트 필드
    private JLabel messageLabel; // 메시지를 표시하는 라벨
    private JLabel timerLabel; // 남은 시간을 표시하는 라벨
    private JLabel CountLabel; // 남은 시도 횟수를 표시하는 라벨
    private Timer timer; // 게임 타이머

    private JButton playAgainButton; // 다시 하기 버튼
    private JButton differentGameButton; // 다른 게임하기 버튼
    private JButton exitButton; // 나가기 버튼

    private static final String RANKING_FILE_PREFIX = "ranking"; // 랭킹 파일 접두사
    private static final int TIME_LIMIT_EASY = 65; // 쉬움 난이도 시간 제한
    private static final int TIME_LIMIT_NORMAL = 60; // 보통 난이도 시간 제한
    private static final int TIME_LIMIT_HARD = 55; // 어려움 난이도 시간 제한
    private static final int TIME_LIMIT_VERY_HARD = 50; // 아주 어려움 난이도 시간 제한
    private static final int MAX_GUESSES = 20; // 최대 시도 횟수

    // 사용자 정보를 담을 2D 배열 선언
    private static String[][] users = new String[10000][2]; // 최대 10000명 사용자, [0] 아이디, [1] 비밀번호
    private static int userCount = 0; // 현재까지 등록된 사용자 수

    public NumberGuessingGameGUI() {
        setTitle("숫자 맞추기 게임");
        setSize(400, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 로고 이미지를 아이콘으로 설정
        ImageIcon icon = new ImageIcon("images/UP&DOWN.jpeg");
        setIconImage(icon.getImage()); // 프레임 아이콘 설정

        showStartScreen(); // 시작 화면 표시
    }


    // 로고 이미지 추가
    private void showStartScreen() {
        JPanel startPanel = new JPanel(new BorderLayout());
        startPanel.setBackground(Color.WHITE); // 배경색 설정

        // 로고 이미지 추가
        ImageIcon logo = new ImageIcon("images/UP&DOWN.jpeg");
        JLabel imageLabel = new JLabel(logo);
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        startPanel.add(imageLabel, BorderLayout.NORTH);

        // 버튼 패널 생성
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1));
        JButton startButton = new JButton("시작하기");
        startButton.addActionListener(e -> showLoginOrSignup()); // 로그인, 회원가입 표시
        
        JButton gameRulesButton = new JButton("게임설명");
        gameRulesButton.addActionListener(e -> showGameRules()); // 게임 규칙 표시

        JButton rankingButton = new JButton("랭킹 보기");
        rankingButton.addActionListener(e -> displayRanking()); // 랭킹 보기

        JButton exitButton = new JButton("종료하기");
        exitButton.addActionListener(e -> System.exit(0)); // 애플리케이션 종료

        // 버튼 추가
        buttonPanel.add(startButton);
        buttonPanel.add(gameRulesButton);
        buttonPanel.add(rankingButton);
        buttonPanel.add(exitButton);

        startPanel.add(buttonPanel, BorderLayout.CENTER); // 패널에 버튼 추가
        setContentPane(startPanel); // 시작 화면 설정
        revalidate();
        repaint();
    }
    
 // 로그인 또는 회원가입 화면 표시
    private void showLoginOrSignup() {
        String[] options = {"로그인", "회원가입"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "로그인 또는 회원가입을 선택하세요.",
                "로그인 / 회원가입",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) {
            showLogin(); // 로그인 화면
        } else if (choice == 1) {
            showSignup(); // 회원가입 화면
        }
    }

    // 로그인 화면
    private void showLogin() {
        JTextField usernameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);

        JPanel loginPanel = new JPanel(new GridLayout(3, 2));
        loginPanel.add(new JLabel("아이디: "));
        loginPanel.add(usernameField);
        loginPanel.add(new JLabel("비밀번호: "));
        loginPanel.add(passwordField);

        int option = JOptionPane.showConfirmDialog(this, loginPanel, "로그인", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            // 로그인 시 사용자의 정보가 2D 배열에 존재하는지 확인
            boolean userFound = false;
            for (int i = 0; i < userCount; i++) {
                if (users[i][0].equals(username) && users[i][1].equals(password)) {
                    playerName = username; // 로그인 시 아이디 저장
                    userFound = true;
                    JOptionPane.showMessageDialog(this, "로그인 성공!", "알림", JOptionPane.INFORMATION_MESSAGE);
                    selectMode(); // 모드 선택
                    break;
                }
            }

            if (!userFound) {
                JOptionPane.showMessageDialog(this, "아이디 또는 비밀번호가 잘못되었습니다.", "로그인 실패", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // 회원가입 화면
    private void showSignup() {
        JTextField usernameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);

        JPanel signupPanel = new JPanel(new GridLayout(3, 2));
        signupPanel.add(new JLabel("아이디: "));
        signupPanel.add(usernameField);
        signupPanel.add(new JLabel("비밀번호: "));
        signupPanel.add(passwordField);

        int option = JOptionPane.showConfirmDialog(this, signupPanel, "회원가입", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            // 아이디 정규식: 공백, 특수문자 금지, 한글 허용
            if (!Pattern.matches("^[a-zA-Z0-9가-힣]+$", username)) {
                JOptionPane.showMessageDialog(this, "아이디는 공백, 특수문자, 한글을 제외한 문자만 허용됩니다.", "회원가입 실패", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 비밀번호 공백 체크
            if (password.contains(" ")) {
                JOptionPane.showMessageDialog(this, "비밀번호는 공백을 포함할 수 없습니다.", "회원가입 실패", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 이미 사용자가 있는지 확인
            boolean userExists = false;
            for (int i = 0; i < userCount; i++) {
                if (users[i][0].equals(username)) {
                    userExists = true;
                    break;
                }
            }

            if (userExists) {
                JOptionPane.showMessageDialog(this, "이미 존재하는 아이디입니다.", "회원가입 실패", JOptionPane.ERROR_MESSAGE);
            } else {
                users[userCount][0] = username; // 아이디 저장
                users[userCount][1] = password; // 비밀번호 저장
                userCount++; // 사용자 수 증가
                JOptionPane.showMessageDialog(this, "회원가입 성공!", "알림", JOptionPane.INFORMATION_MESSAGE);
                showLogin(); // 로그인 화면으로 이동
            }
        }
    }

 // 게임 규칙을 파일에서 읽어서 표시하는 메서드
    private void showGameRules() {
        StringBuilder gameRules = new StringBuilder();
        
        try (BufferedReader reader = new BufferedReader(new FileReader("gameRules.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                gameRules.append(line).append("\n"); // 파일에서 읽은 내용 추가
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // 읽어온 게임 규칙을 대화 상자로 표시
        JOptionPane.showMessageDialog(this, gameRules.toString(), "게임 룰", JOptionPane.INFORMATION_MESSAGE);
        showStartScreen(); // 시작 화면으로 돌아가기
    }

    // 게임 모드를 선택하는 메서드
    private void selectMode() {
        // 게임 모드 선택을 위한 버튼 배열
        String[][] options = {
            {"양수 모드", "음수 모드", "양수&음수 모드"},
            {"양수 시간초 모드", "음수 시간초 모드", "양수&음수 시간초 모드"}
        };

        // 선택할 모드 버튼을 추가할 패널 생성
        JPanel panel = new JPanel(new GridLayout(options.length, 2));
        for (String[] optionPair : options) {
            for (String option : optionPair) {
                if (!option.isEmpty()) {
                    // 각 모드에 대한 버튼 생성
                    JButton button = new JButton(option);
                    // 버튼 클릭 시 선택한 모드 설정
                    button.addActionListener(e -> {
                        currentMode = option; // 선택한 모드 저장
                        isTimeLimitMode = option.contains("시간초"); // 시간 제한 모드 여부 설정
                        selectDifficulty(); // 난이도 선택으로 이동
                    });
                    panel.add(button); // 패널에 버튼 추가
                }
            }
        }

        // 모드 선택 대화 상자 표시
        int result = JOptionPane.showConfirmDialog(this, panel, "모드 선택", JOptionPane.OK_CANCEL_OPTION);
        
        // 취소 또는 닫기 시 아무 작업도 하지 않음
        if (result == JOptionPane.CANCEL_OPTION || result == JOptionPane.CLOSED_OPTION) {
            return;
        }
    }

    // 난이도를 선택하는 메서드
    private void selectDifficulty() {
        // 난이도 선택을 위한 옵션 배열
        String[] options = {"쉬움", "보통", "어려움", "아주 어려움"};
        
        // JOptionPane을 사용하여 난이도 선택 대화 상자 표시
        int choice = JOptionPane.showOptionDialog(
                this,
                "난이도를 선택하세요:", // 대화 상자 메시지
                "난이도 선택",           // 대화 상자 제목
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,                // 선택지
                options[1]              // 기본 선택값 (보통)
        );

        // 선택된 난이도에 따라 숫자 범위 설정
        difficultyLevel = options[choice]; // 난이도 설정

        setNumberRange(choice);

        // 타이머 설정 (시간 제한 모드일 경우)
        if (isTimeLimitMode) {
            startTime = System.currentTimeMillis(); // 시작 시간 기록
            int timeLimit = (choice == 0) ? TIME_LIMIT_EASY :
                            (choice == 1) ? TIME_LIMIT_NORMAL :
                            (choice == 2) ? TIME_LIMIT_HARD : TIME_LIMIT_VERY_HARD;

            // 타이머 생성
            timer = new Timer();
            timer.scheduleAtFixedRate(new TimerTask() {
                public void run() {
                    long elapsedTime = (System.currentTimeMillis() - startTime) / 1000; // 경과 시간 계산
                    if (elapsedTime >= timeLimit) {
                        timer.cancel(); // 시간이 초과되면 타이머 중지
                        endGame(false); // 게임 종료
                    }
                    updateTimerLabel(timeLimit - elapsedTime); // 타이머 업데이트
                }
            }, 0, 1000); // 1초마다 실행
        }

        startGame(); // 게임 시작
    }

    // 난이도 선택에 맞는 숫자 범위를 설정하는 메서드
    private void setNumberRange(int choice) {
        // 현재 모드에 따라 숫자 범위 설정
        if (currentMode.equals("양수 모드")) {
            minNumber = 1; // 양수 모드는 최소값 1
            maxNumber = getMaxNumber(choice); // 선택된 난이도에 맞는 최대값 설정
        } else if (currentMode.equals("음수 모드")) {
            minNumber = getMinNumber(choice); // 선택된 난이도에 맞는 최소값 설정
            maxNumber = -1; // 음수 모드는 최대값을 -1로 설정
        } else if (currentMode.equals("양수&음수 모드")) {
            minNumber = getMinNumber(choice); // 선택된 난이도에 맞는 최소값 설정
            maxNumber = getMaxNumber(choice); // 선택된 난이도에 맞는 최대값 설정
        } else if (isTimeLimitMode) {
            // 시간 초 모드에 대한 처리
            if (currentMode.equals("양수 시간초 모드")) {
                minNumber = 1; // 양수 시간 초 모드는 최소값 1
                maxNumber = getMaxNumber(choice); // 선택된 난이도에 맞는 최대값 설정
            } else if (currentMode.equals("음수 시간초 모드")) {
                minNumber = getMinNumber(choice); // 선택된 난이도에 맞는 최소값 설정
                maxNumber = -1; // 음수 시간 초 모드는 최대값을 -1로 설정
            } else if (currentMode.equals("양수&음수 시간초 모드")) {
                minNumber = getMinNumber(choice); // 선택된 난이도에 맞는 최소값 설정
                maxNumber = getMaxNumber(choice); // 선택된 난이도에 맞는 최대값 설정
            }
        }
    }

    // 난이도 선택에 따라 최소값을 반환하는 메서드
    private long getMinNumber(int choice) {
        // 선택된 난이도에 맞는 최소값 반환
        switch (choice) {
            case 0: return -100;   // 쉬움
            case 1: return -1000;  // 보통
            case 2: return -10000; // 어려움
            case 3: return -100000; // 아주 어려움
            default: return 0;      // 기본값 (0)
        }
    }

    // 난이도 선택에 따라 최대값을 반환하는 메서드
    private long getMaxNumber(int choice) {
        // 선택된 난이도에 맞는 최대값 반환
        switch (choice) {
            case 0: return 100;    // 쉬움
            case 1: return 1000;   // 보통
            case 2: return 10000;  // 어려움
            case 3: return 100000; // 아주 어려움
            default: return 0;     // 기본값 (0)
        }
    }

    // 게임을 시작하는 메서드
    private void startGame() {
        // 게임 시작 시간을 기록 (현재 시간)
        startTime = System.currentTimeMillis();
        
        // 랜덤 숫자 생성
        numberToGuess = generateRandomNumber();
        
        // 시도 횟수를 초기화
        guessCount = 0;

        // 게임 패널 생성 (UI 요소 배치할 패널)
        JPanel gamePanel = new JPanel();
        gamePanel.setLayout(new GridLayout(7, 1)); // 7개의 행과 1개의 열로 구성된 그리드 레이아웃 설정

        // 게임 시작 메시지와 UI 요소 초기화
        messageLabel = new JLabel("숫자를 입력하세요. 숫자 범위: " + minNumber + "부터 " + maxNumber + "까지");
        inputField = new JTextField(); // 숫자를 입력받을 텍스트 필드 생성
        
        // 텍스트 필드에 입력된 값을 확인하고 Enter 키가 눌렸을 때 makeGuess() 메서드 호출
        inputField.addActionListener(e -> makeGuess());

        // "다시 하기" 버튼 생성 및 이벤트 리스너 추가
        playAgainButton = new JButton("다시 하기");
        playAgainButton.addActionListener(e -> startGame()); // 다시 하기 버튼 클릭 시 startGame() 호출 (게임 재시작)

        // "다른 게임하기" 버튼 생성 및 이벤트 리스너 추가
        differentGameButton = new JButton("다른 게임하기");
        differentGameButton.addActionListener(e -> selectMode()); // 다른 게임하기 버튼 클릭 시 selectMode() 호출 (모드 선택 화면)

        // "나가기" 버튼 생성 및 이벤트 리스너 추가
        exitButton = new JButton("나가기");
        exitButton.addActionListener(e -> showStartScreen()); // 나가기 버튼 클릭 시 showStartScreen() 호출 (시작 화면으로 이동)

        // 시도 횟수 라벨 생성 (게임의 시도 횟수와 최대 횟수 표시)
        CountLabel = new JLabel("시도 횟수: " + guessCount + "번(최대 " + MAX_GUESSES + "번)");

        // 타이머 라벨 생성 (시간 제한 모드일 경우 남은 시간을 표시)
        timerLabel = new JLabel(isTimeLimitMode ? "남은 시간: " + (TIME_LIMIT_EASY) + "초" : "");

        // 게임 패널에 UI 요소 추가
        gamePanel.add(messageLabel); // 메시지 라벨 추가
        gamePanel.add(inputField);   // 입력 필드 추가
        gamePanel.add(playAgainButton); // 다시 하기 버튼 추가
        gamePanel.add(differentGameButton); // 다른 게임하기 버튼 추가
        gamePanel.add(exitButton); // 나가기 버튼 추가
        gamePanel.add(CountLabel); // 시도 횟수 라벨 추가
        
        // 시간 제한 모드일 경우 타이머 라벨 추가
        if (isTimeLimitMode) {
            gamePanel.add(timerLabel);
        }

        // 설정된 게임 패널을 화면에 표시
        setContentPane(gamePanel); // 게임 화면을 설정
        revalidate(); // 레이아웃 재검토
        repaint(); // 화면 다시 그리기
    }

    // 주어진 범위 내에서 랜덤한 숫자를 생성하는 메서드
    private long generateRandomNumber() {
        long randomNum;
        // 유효한 랜덤 숫자가 생성될 때까지 반복
        do {
            randomNum = new Random().nextLong() % (maxNumber - minNumber + 1) + minNumber; // 랜덤 숫자 생성
        } while (randomNum < minNumber || randomNum > maxNumber); // 생성된 숫자가 범위를 벗어나면 다시 생성
        return randomNum; // 유효한 랜덤 숫자 반환
    }

    // 남은 시간을 타이머 라벨에 업데이트하는 메서드
    private void updateTimerLabel(long timeLeft) {
        // Swing 이벤트 큐에서 타이머 라벨을 업데이트
        SwingUtilities.invokeLater(() -> timerLabel.setText("남은 시간: " + timeLeft + "초"));
    }

    // 사용자의 추측을 처리하는 메서드
    private void makeGuess() {
        try {
            // 입력된 숫자를 읽어 Long 타입으로 변환
            long playerGuess = Long.parseLong(inputField.getText());

            // 입력한 숫자가 범위 내에 있는지 확인
            if (playerGuess < minNumber || playerGuess > maxNumber) {
                // 범위를 벗어난 숫자가 입력되었을 때 메시지 표시
                messageLabel.setText("입력한 숫자가 범위를 초과했습니다. " + minNumber + "부터 " + maxNumber + "까지 입력하세요.");
                return; // 범위가 초과되면 더 이상 진행하지 않음
            }

            // 시도 횟수 증가
            guessCount++; 
            // 남은 시도 횟수를 화면에 업데이트
            CountLabel.setText("시도 횟수: " + guessCount + "번(최대 " + MAX_GUESSES + "번)");

            // 시도 횟수가 최대 횟수를 초과하면 게임 종료
            if (guessCount > MAX_GUESSES) {
                endGame(false); // 최대 시도 횟수를 초과하면 게임 종료 (실패)
                return;
            }

            // 추측한 숫자가 정답과 비교하여 결과를 출력
            if (playerGuess < numberToGuess) {
                // 추측한 숫자가 정답보다 작은 경우
                messageLabel.setText("Up | " + minNumber + "부터 " + maxNumber + "까지 입니다."); // 더 큰 숫자를 입력하라는 메시지
            } else if (playerGuess > numberToGuess) {
                // 추측한 숫자가 정답보다 큰 경우
                messageLabel.setText("Down | " + minNumber + "부터 " + maxNumber + "까지 입니다."); // 더 작은 숫자를 입력하라는 메시지
            } else {
                // 추측한 숫자가 정답인 경우
                endGame(true); // 정답을 맞췄으므로 게임 종료 (성공)
            }
        } catch (NumberFormatException e) {
            // 숫자가 아닌 값을 입력한 경우
            messageLabel.setText("유효한 숫자를 입력하세요."); // 유효하지 않은 입력에 대한 안내 메시지
        }
    }

    // 게임 종료 처리 메서드
    private void endGame(boolean won) {
        // 게임 종료 시 타이머가 존재하면 타이머 중지
        if (timer != null) {
            timer.cancel(); // 타이머 취소
        }

        // 게임 종료 시 경과 시간 계산 (초 단위)
        long elapsedTime = (System.currentTimeMillis() - startTime) / 1000; // 경과 시간 (초)

        String message;
        if (won) {
            // 게임에서 승리한 경우
            message = "축하합니다! 정답을 맞추셨습니다.\n" +
                      "정답: " + numberToGuess + "\n" +
                      "시도 횟수: " + guessCount + "회\n" +
                      (isTimeLimitMode ? "소요된 시간: " + elapsedTime + "초" : "소요된 시간: 무한");

            // 랭킹 저장
            saveRanking(true);
        } else {
            // 게임에서 실패한 경우
            message = "시간 초과 또는 시도 횟수를 초과하여 게임이 종료되었습니다.\n" +
                      "정답: " + numberToGuess + "\n" +
                      "시도 횟수: " + guessCount + "회";
        }

        // 결과 대화 상자 표시
        JOptionPane.showMessageDialog(this, message, "게임 종료", JOptionPane.INFORMATION_MESSAGE);

        // 게임 종료 후 시작 화면으로 돌아가기
        showStartScreen();
    }

    public void saveRanking(boolean won) {
        if (won) { // 게임에서 승리한 경우에만 랭킹을 저장
            long elapsedTime = (System.currentTimeMillis() - startTime) / 1000; // 게임 경과 시간 계산

            // Player 객체 생성 (기본 생성자 사용)
            Player player = new Player();
            player.name = playerName;
            player.mode = currentMode;
            player.difficulty = difficultyLevel;
            player.guessCount = guessCount;
            player.elapsedTime = elapsedTime;

            // 랭킹 저장
            Player.saveRanking(player);
        }
    }

    // 저장된 랭킹을 화면에 표시하는 메서드
    private void displayRanking() {
        String rankingFileName = RANKING_FILE_PREFIX + ".txt"; // 플레이어별 랭킹 파일 이름 생성
        File rankingFile = new File(rankingFileName); // 파일 객체 생성

        // 디버깅: 파일 경로 출력
        System.out.println("순위 파일 경로: " + rankingFile.getAbsolutePath());

        // 파일이 존재하지 않으면 랭킹 기록이 없다고 알림
        if (!rankingFile.exists()) {
            JOptionPane.showMessageDialog(this, "랭킹 기록이 없습니다.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(rankingFile))) {
            String line;
            String[] rankingData = new String[100]; // 파일에서 읽은 데이터를 저장할 배열 (최대 100개 데이터 가정)
            int index = 0;

            // 파일에서 데이터를 읽고 배열에 저장
            while ((line = reader.readLine()) != null) {
                rankingData[index] = line;
                index++;
            }

            // 실제로 읽은 데이터가 없다면 알림
            if (index == 0) {
                JOptionPane.showMessageDialog(this, "랭킹 기록이 없습니다.");
                return;
            }

            // 정렬
            // 시도 횟수와 소요 시간 기준으로 정렬 (배열 내에서 직접 정렬)
            for (int i = 0; i < index - 1; i++) {
                for (int j = i + 1; j < index; j++) {
                    String[] data1 = rankingData[i].split(",");
                    String[] data2 = rankingData[j].split(",");

                    int attempts1 = Integer.parseInt(data1[3]);
                    int attempts2 = Integer.parseInt(data2[3]);

                    int time1 = Integer.parseInt(data1[4]);
                    int time2 = Integer.parseInt(data2[4]);

                    // 첫 번째 조건: 시도 횟수 기준 오름차순 정렬
                    // 두 번째 조건: 시도 횟수가 동일하면 소요 시간이 적은 순으로 오름차순 정렬
                    if (attempts1 > attempts2 || (attempts1 == attempts2 && time1 > time2)) {
                        // 데이터 교환
                        String temp = rankingData[i];
                        rankingData[i] = rankingData[j];
                        rankingData[j] = temp;
                    }
                }
            }

            // 랭킹 데이터를 StringBuilder에 추가
            StringBuilder rankingBuilder = new StringBuilder();
            for (int i = 0; i < index; i++) {
                String[] data = rankingData[i].split(",");
                rankingBuilder.append(String.format(1+i+". %s, %s, 난이도: %s, 시도 횟수: %s회, 소요 시간: %s초\n",
                        data[0], data[1], data[2], data[3], data[4]));
            }

            // 랭킹을 메시지로 표시
            JOptionPane.showMessageDialog(this, rankingBuilder.toString(), "랭킹", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            e.printStackTrace(); // 예외 발생 시 출력
        }
    }
	
	// 프로그램 실행 메서드
	public static void main(String[] args) {
	    // 프로그램을 실행하는 부분
	    SwingUtilities.invokeLater(() -> {
	        NumberGuessingGameGUI game = new NumberGuessingGameGUI(); // 게임 GUI 생성
	        game.setVisible(true); // 게임 GUI를 화면에 표시
	    });
	}
}
