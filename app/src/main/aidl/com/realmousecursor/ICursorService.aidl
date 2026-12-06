
package com.realmousecursor;

interface ICursorService {
    int getServiceVersion();
    boolean isServiceAlive();
    void destroy() = 16777114;
}
