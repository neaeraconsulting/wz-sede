package wyo.dot.conadmin.mappers;

import org.mapstruct.Mapper;

@Mapper
public class EnumMapper {
  /**
   * Formats an enum value by stripping a given prefix, replacing underscores with spaces,
   * and capitalizing the first letter of each word.
   *
   * @param enumValue the stringified enum value
   * @param prefix the prefix to strip
   * @return the formatted string with prefix stripped and underscores replaced with spaces
   */
  public static String formatEnumWithPrefixStrip(String enumValue, String prefix) {
    if (enumValue == null || !enumValue.startsWith(prefix)) {
      return enumValue;
    }

    String withoutPrefix = enumValue.substring(prefix.length());
    String[] words = withoutPrefix.split("_");

    StringBuilder result = new StringBuilder();
    for (int i = 0; i < words.length; i++) {
      if (i > 0) {
        result.append(" ");
      }
      String word = words[i];
      result.append(word.charAt(0)).append(word.substring(1).toLowerCase());
    }

    return result.toString();
  }
}
