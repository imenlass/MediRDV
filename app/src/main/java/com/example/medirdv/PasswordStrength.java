package com.example.medirdv;

public final class PasswordStrength {
    public static final int MIN_LENGTH = 8;

    public static final int LEVEL_EMPTY = 0;
    public static final int LEVEL_WEAK = 1;
    public static final int LEVEL_FAIR = 2;
    public static final int LEVEL_GOOD = 3;
    public static final int LEVEL_STRONG = 4;

    public final boolean hasMinLength;
    public final boolean hasUpperCase;
    public final boolean hasLowerCase;
    public final boolean hasDigit;
    public final boolean hasSymbol;
    public final int satisfiedCount;
    public final int level;

    private PasswordStrength(boolean len, boolean up, boolean low, boolean dig, boolean sym) {
        this.hasMinLength = len;
        this.hasUpperCase = up;
        this.hasLowerCase = low;
        this.hasDigit = dig;
        this.hasSymbol = sym;
        int s = 0;
        if (len) s++;
        if (up) s++;
        if (low) s++;
        if (dig) s++;
        if (sym) s++;
        this.satisfiedCount = s;

        if (s == 0) this.level = LEVEL_EMPTY;
        else if (s <= 2) this.level = LEVEL_WEAK;
        else if (s == 3) this.level = LEVEL_FAIR;
        else if (s == 4) this.level = LEVEL_GOOD;
        else this.level = LEVEL_STRONG;
    }

    public static PasswordStrength evaluate(String password) {
        if (password == null) password = "";
        boolean len = password.length() >= MIN_LENGTH;
        boolean up = false, low = false, dig = false, sym = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) up = true;
            else if (Character.isLowerCase(c)) low = true;
            else if (Character.isDigit(c)) dig = true;
            else if (!Character.isWhitespace(c)) sym = true;
        }
        return new PasswordStrength(len, up, low, dig, sym);
    }

    public boolean isValid() {
        return hasMinLength && hasUpperCase && hasLowerCase && hasDigit && hasSymbol;
    }
}
