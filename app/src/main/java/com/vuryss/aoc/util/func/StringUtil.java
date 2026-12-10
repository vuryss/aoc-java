package com.vuryss.aoc.util.func;

import com.vuryss.aoc.util.Regex;
import io.vavr.collection.List;

public class StringUtil {
    public static List<Integer> ints(String s) {
        return List.ofAll(Regex.matchAll("\\d+", s)).map(Integer::parseInt);
    }
}
