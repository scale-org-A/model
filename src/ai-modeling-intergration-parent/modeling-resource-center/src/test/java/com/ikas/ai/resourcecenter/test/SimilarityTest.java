package com.ikas.ai.resourcecenter.test;

public class SimilarityTest {

    public static void main(String[] args) {
        String str1 = "#1机组";
        String str2 = "#机组1";

        int[][] dp = new int[str1.length()+1][str2.length()+1];
        for (int i = 0; i <= str1.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= str2.length(); j++) {
            dp[0][j] = j;
        }
        for (int i = 1; i <= str1.length(); i++) {
            for (int j = 1; j <= str2.length(); j++) {
                int cost = (str1.charAt(i-1) == str2.charAt(j-1)) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(dp[i-1][j] + 1, dp[i][j-1] + 1), dp[i-1][j-1] + cost);
            }
        }
        int distance = dp[str1.length()][str2.length()];
        double maxDistance = Math.max(str1.length(), str2.length());
        double similarity = 1.0 - (double)distance / maxDistance;

        System.out.println("Similarity: " + similarity);
    }

}
