package demo.model;

public class Option {
    public final String value;
    public final String text;

    public Option(String value, String text) {
        this.value = value;
        this.text = text;
    }

    public String getValue() {return value;}
    public String getText() {return text;}
}