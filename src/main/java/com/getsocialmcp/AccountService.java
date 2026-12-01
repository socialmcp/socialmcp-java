package com.getsocialmcp;

import com.getsocialmcp.models.Account;
import com.getsocialmcp.models.AccountUpdateParams;
import com.getsocialmcp.models.Link;
import com.getsocialmcp.models.Network;
import java.util.Collections;
import java.util.List;

/** Your connected social accounts. */
public final class AccountService {
  private final Transport t;

  AccountService(Transport t) {
    this.t = t;
  }

  /** Your connected social accounts. */
  public List<Account> list() {
    return list(RequestOptions.NONE);
  }

  public List<Account> list(RequestOptions options) {
    return t.request(new Transport.Req("GET", "/accounts"), Types.listOf(Account.class), "accounts", options);
  }

  /** Change an account's settings. */
  public Account update(String id, AccountUpdateParams params) {
    return update(id, params, RequestOptions.NONE);
  }

  public Account update(String id, AccountUpdateParams params, RequestOptions options) {
    return t.request(new Transport.Req("PATCH", "/accounts/" + Transport.path(id)).json(params.toMap()), Account.class, options);
  }

  /** A single-use link (10 minutes) that opens the dashboard to connect an account on this network. */
  public Link connect(Network network) {
    return connect(network, RequestOptions.NONE);
  }

  public Link connect(Network network, RequestOptions options) {
    return t.request(
        new Transport.Req("POST", "/accounts/connect").json(Collections.singletonMap("network", network.value())),
        Link.class,
        options);
  }
}
