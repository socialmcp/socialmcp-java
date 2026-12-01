package com.getsocialmcp.models;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Who you are, your settings, connected accounts, and your plan with what you've used. */
public final class Me extends ApiObject {
  private User user;
  private Session session;
  private Settings settings;
  private List<Account> accounts;
  private List<Network> connectableNetworks;
  private Plan plan;
  private Billing billing;

  private Me() {}

  public User getUser() {
    return user;
  }

  public Session getSession() {
    return session;
  }

  public Settings getSettings() {
    return settings;
  }

  public List<Account> getAccounts() {
    return list(accounts);
  }

  /** Networks you can connect and post to now. */
  public List<Network> getConnectableNetworks() {
    return list(connectableNetworks);
  }

  public Plan getPlan() {
    return plan;
  }

  public Billing getBilling() {
    return billing;
  }

  public static final class User extends ApiObject {
    private String id;
    private String name;
    private String email;
    private String plan;
    private String role;
    private boolean paused;

    private User() {}

    public String getId() {
      return id;
    }

    public String getName() {
      return name;
    }

    public String getEmail() {
      return email;
    }

    /** Plan id. */
    public String getPlan() {
      return plan;
    }

    /** user or admin */
    public String getRole() {
      return role;
    }

    public boolean isPaused() {
      return paused;
    }
  }

  public static final class Session extends ApiObject {
    private boolean limited;

    private Session() {}

    public boolean isLimited() {
      return limited;
    }
  }

  /** Your plan, its limits (null values mean no limit) and what you've used this day and month. */
  public static final class Plan extends ApiObject {
    private PlanInfo plan;
    private Map<String, Object> limits;
    private String day;
    private String month;
    private Map<String, Object> used;
    private LinkCredits linkCredits;
    private List<PlanAccount> accounts;

    private Plan() {}

    public PlanInfo getPlan() {
      return plan;
    }

    /** e.g. postsPerDay, xPostsPerMonth, minutesBetweenPosts. A null value means no limit. */
    public Map<String, Object> getLimits() {
      return map(limits);
    }

    /** The day the usage counts are for, e.g. 2026-12-01. */
    public String getDay() {
      return day;
    }

    /** The month the usage counts are for, e.g. 2026-12. */
    public String getMonth() {
      return month;
    }

    public Map<String, Object> getUsed() {
      return map(used);
    }

    /** X link posts bought on top of the plan, used once the month's included ones are used up. */
    public Optional<LinkCredits> getLinkCredits() {
      return Optional.ofNullable(linkCredits);
    }

    /** Each connected account: whether the plan includes it, and how many posts it made today. */
    public List<PlanAccount> getAccounts() {
      return list(accounts);
    }
  }

  public static final class LinkCredits extends ApiObject {
    private int balance;
    private int usedThisMonth;

    private LinkCredits() {}

    /** Bought X link posts left. They never expire. */
    public int getBalance() {
      return balance;
    }

    /** Bought X link posts used this month, after the included ones. */
    public int getUsedThisMonth() {
      return usedThisMonth;
    }
  }

  public static final class PlanAccount extends ApiObject {
    private String id;
    private Network network;
    private boolean inPlan;
    private int postsToday;
    private Integer postsTodayLimit;
    private Integer xPostsEver;

    private PlanAccount() {}

    public String getId() {
      return id;
    }

    public Network getNetwork() {
      return network;
    }

    /** false: connected but not included in the plan, so it can't post. */
    public boolean isInPlan() {
      return inPlan;
    }

    public int getPostsToday() {
      return postsToday;
    }

    /** Empty: no daily limit. */
    public Optional<Integer> getPostsTodayLimit() {
      return Optional.ofNullable(postsTodayLimit);
    }

    /** X posts in total on this account (Free plan). */
    public Optional<Integer> getXPostsEver() {
      return Optional.ofNullable(xPostsEver);
    }
  }

  public static final class PlanInfo extends ApiObject {
    private String id;
    private String name;

    private PlanInfo() {}

    public String getId() {
      return id;
    }

    public String getName() {
      return name;
    }
  }

  public static final class Billing extends ApiObject {
    private boolean available;
    private boolean subscribed;
    private String status;
    private String periodEnd;
    private boolean cancelAtPeriodEnd;

    private Billing() {}

    /** Whether paid plans can be bought now. */
    public boolean isAvailable() {
      return available;
    }

    public boolean isSubscribed() {
      return subscribed;
    }

    /** e.g. active or past_due. */
    public Optional<String> getStatus() {
      return Optional.ofNullable(status);
    }

    /** Next renewal, or when a cancelled plan ends. */
    public Optional<Instant> getPeriodEnd() {
      return optInstant(periodEnd);
    }

    public boolean isCancelAtPeriodEnd() {
      return cancelAtPeriodEnd;
    }
  }
}
