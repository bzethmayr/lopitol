package net.bzethmayr.lopitol.declarations;

import java.util.List;

public interface TestsRangeAlphabet {
    List<String> ALPHA_LOWER_A_TO_C = List.of("(a)", "(b)", "(c)");
    List<String> ALPHA_UPPER_A_TO_C = List.of("(A)", "(B)", "(C)");
    List<String> NUMERIC_1_TO_3 = List.of("(1)", "(2)", "(3)");
    List<String> ROMAN_LOWER_I_TO_III = List.of("(i)", "(ii)", "(iii)");
    List<String> ROMAN_UPPER_I_TO_III = List.of("(I)", "(II)", "(III)");
}
