package wyo.dot.conadmin.mappers;

import java.net.URI;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface HyperlinkMapper {

  default URI hyperlinkStringToHyperlinkURI(String uriString) {
    if (null == uriString) {
      return null;
    }
    return URI.create(uriString);
  }

  default String hyperlinkURIToString(URI hyperlink) {
    if (hyperlink == null) {
      return null;
    }
    return hyperlink.toString();
  }
}
