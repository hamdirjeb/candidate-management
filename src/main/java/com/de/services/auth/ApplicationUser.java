package com.de.services.auth;

import java.util.Collection;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class ApplicationUser extends User {

  @Getter
  private Integer id;

  @Getter
  private String userName;

  @Getter
  private String displayName;

  @Getter
  private String avatar;

  @Getter
  private String role;

  public ApplicationUser(
      Integer id,
      String userName,
      String displayName,
      String avatar,
      String username,
      String password,
      String role,
      Collection<? extends GrantedAuthority> authorities
  ) {
    super(username, password, authorities);
    this.id = id;
    this.userName = userName;
    this.displayName = displayName;
    this.avatar = avatar;
    this.role = role;
  }

}
