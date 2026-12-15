package jp.co.sfrontier.ss3.app.game.highlow.domain;

/**
 * トランプのカードの定義<br>
 * 比較では A を 14 として扱う
 */
public record Card(int rank, Suit suit) {

    public enum Suit {
        HEART, SPADE, CLUB, DIAMOND
    }
    
    /**
     * トランプの画面表示用の文字(数字)。JSONでは label として返す。
     * @return トランプの画面表示用の文字
     */
    public String getLabel() {
        return switch (rank) {
            case 11 -> "J";
            case 12 -> "Q";
            case 13 -> "K";
            case 14 -> "A";
            default -> Integer.toString(rank);
        };
    }
}
