package com.gu.cafeteria.models;

/**
 * Represents a system user — student, staff member, or administrator.
 *
 * <p>Role determines which features are accessible:
 * <ul>
 *   <li>STUDENT / STAFF — browse menu, place pre-orders, pay online.</li>
 *   <li>KITCHEN_STAFF  — view incoming orders, update order status.</li>
 *   <li>ADMIN          — manage menu, view reports, manage inventory.</li>
 * </ul>
 */
public class User {

  public enum Role {
    STUDENT,
    STAFF,
    KITCHEN_STAFF,
    ADMIN
  }

  private final String userId;
  private final String name;
  private final String email;
  private final Role role;

  public User(String userId, String name, String email, Role role) {
    this.userId = userId;
    this.name   = name;
    this.email  = email;
    this.role   = role;
  }

  public String getUserId() { return userId; }
  public String getName()   { return name;   }
  public String getEmail()  { return email;  }
  public Role   getRole()   { return role;   }

  @Override
  public String toString() {
    return String.format("User{id='%s', name='%s', role=%s}", userId, name, role);
  }
}
