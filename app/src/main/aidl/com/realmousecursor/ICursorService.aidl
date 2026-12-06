
package com.realmousecursor;

interface ICursorService {
    int getServiceVersion() = 1;
    boolean isServiceAlive() = 2;
    void destroy() = 16777114;
}
