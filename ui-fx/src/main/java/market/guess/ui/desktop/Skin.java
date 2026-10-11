package market.guess.ui.desktop;

public enum Skin {
  ROSE_PINE_DAWN("Rosé Pine Dawn", "CaskaydiaCove NF"),
  CATPPUCCIN("Catppuccin", "JetBrainsMono NF"),
  GRUVBOX("Gruvbox", "FiraCode Nerd Font");

  private final String displayName;
  private final String fontFamily;

  Skin(String displayName, String fontFamily) {
    this.displayName = displayName;
    this.fontFamily = fontFamily;
  }

  public String getDisplayName() {
    return displayName;
  }

  public String getFontFamily() {
    return fontFamily;
  }
}
