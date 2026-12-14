
package simulation;

public interface Barrier {

    void await() throws InterruptedException;
}
