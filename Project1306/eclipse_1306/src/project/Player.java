package project;

import java.io.*;
import java.util.*;

public class Player {
    String name;            // 플레이어 이름
    String mode;            // 게임 모드
    String difficulty;      // 난이도
    int guessCount;         // 시도 횟수
    long elapsedTime;       // 소요 시간 (초 단위)

    // 기본 생성자 (매개변수 없이 호출 가능하도록 기본값 설정)
    public Player() {
        this.name = "";
        this.mode = "";
        this.difficulty = "";
        this.guessCount = 0;
        this.elapsedTime = 0;
    }

    // 생성자 (기존에 있던 생성자)
    public Player(String name, String mode, String difficulty, int guessCount, long elapsedTime) {
        this.name = name;
        this.mode = mode;
        this.difficulty = difficulty;
        this.guessCount = guessCount;
        this.elapsedTime = elapsedTime;
    }

    // 플레이어 정보를 문자열로 반환
    public String getRankingData() {
        return String.format("%s,%s,%s,%d,%d\n", name, mode, difficulty, guessCount, elapsedTime);
    }

    // 랭킹을 파일에 저장하는 메서드
    public static void saveRanking(Player player) {
        String rankingFileName = "ranking.txt"; // 플레이어별 랭킹 파일 이름 생성
        File rankingFile = new File(rankingFileName);

        // 디버깅: 파일 경로 출력
        System.out.println("순위 파일 경로: " + rankingFile.getAbsolutePath());

        StringBuilder newRankingData = new StringBuilder(); // 새로운 랭킹 데이터를 저장할 StringBuilder
        boolean recordExists = false; // 기존 랭킹 기록이 있는지 확인하는 변수

        try {
            // 랭킹 항목 생성
            String newRankingEntry = player.getRankingData();
            String line;

            // 기존 랭킹 파일을 읽어서 새로 추가하거나 덮어쓸 데이터 준비
            if (rankingFile.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(rankingFile))) {
                    // 파일에서 기존 랭킹을 한 줄씩 읽어들임
                    while ((line = reader.readLine()) != null) {
                        String[] data = line.split(","); // 콤마(,)를 기준으로 데이터를 분리

                        // 랭킹 데이터가 유효한지 확인
                        if (data.length == 5 && data[0].equals(player.name) && data[1].equals(player.mode) && data[2].equals(player.difficulty)) {
                            // 더 높은 기록이 있으면 기존 데이터를 덮어쓴다
                            if (Integer.parseInt(data[3]) < player.guessCount || 
                                (Integer.parseInt(data[3]) == player.guessCount && Integer.parseInt(data[4]) > player.elapsedTime)) {
                                newRankingData.append(newRankingEntry); // 새로운 기록을 추가
                                recordExists = true; // 기존 기록이 수정되었음을 표시
                            } else {
                                newRankingData.append(line).append("\n"); // 기존 기록을 그대로 유지
                            }
                        } else {
                            newRankingData.append(line).append("\n"); // 다른 기록은 그대로 추가
                        }
                    }
                }
            }

            // 기존 기록이 없으면 새로운 랭킹을 추가
            if (!recordExists) {
                newRankingData.append(newRankingEntry);
            }

            // 파일에 새로운 랭킹 데이터를 저장
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(rankingFileName))) {
                writer.write(newRankingData.toString());
            }

        } catch (IOException e) {
            e.printStackTrace(); // 예외 발생 시 출력
        }
    }

    // 랭킹을 파일에서 읽어서 리스트로 반환하는 메서드
    public static List<Player> loadRanking() {
        List<Player> playerList = new ArrayList<>();
        File rankingFile = new File("ranking.txt");

        try (BufferedReader reader = new BufferedReader(new FileReader(rankingFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 5) {
                    String name = data[0];
                    String mode = data[1];
                    String difficulty = data[2];
                    int guessCount = Integer.parseInt(data[3]);
                    long elapsedTime = Long.parseLong(data[4]);
                    Player player = new Player(name, mode, difficulty, guessCount, elapsedTime);
                    playerList.add(player);
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // 예외 발생 시 출력
        }
        return playerList;
    }

	public static Player[] loadRankingArray() {
		// TODO Auto-generated method stub
		return null;
	}
}
