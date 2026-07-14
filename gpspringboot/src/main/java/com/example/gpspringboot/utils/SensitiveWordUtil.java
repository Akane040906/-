package com.example.gpspringboot.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SensitiveWordUtil {
    // 系统违禁词库，真实环境可存在数据库中
    private static final List<String> BAD_WORDS = Arrays.asList(
            "傻逼", "弱智", "脑残", "死妈", "垃圾", "贱人", "畜生", "尼玛", "操你", "滚蛋", "毒品", "枪支", "色情", "代考","sb","Sb","sB","SB","你妈","畜生","父亲","爹","母","猪"
    );

    public static List<String> check(String text) {
        List<String> foundWords = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return foundWords;
        }
        for (String badWord : BAD_WORDS) {
            if (text.contains(badWord)) {
                foundWords.add(badWord);
            }
        }
        return foundWords;
    }
}