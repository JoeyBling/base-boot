package com.tynet.saas.common.io;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import java.io.ByteArrayInputStream;
import java.util.Objects;

/**
 * 基于字节数组的同步 Servlet 输入流
 *
 * @author Created by 思伟 on 2026/10/13
 */
public class ByteArrayServletInputStream extends ServletInputStream {

    private final ByteArrayInputStream buffer;

    /** 共享传入数组，不复制数据 */
    public ByteArrayServletInputStream(byte[] bytes) {
        this.buffer = new ByteArrayInputStream(bytes);
    }

    @Override
    public int read() {
        return buffer.read();
    }

    @Override
    public int read(byte[] bytes, int offset, int length) {
        return buffer.read(bytes, offset, length);
    }

    @Override
    public long skip(long length) {
        return buffer.skip(length);
    }

    @Override
    public int available() {
        return buffer.available();
    }

    @Override
    public void mark(int readLimit) {
        buffer.mark(readLimit);
    }

    @Override
    public void reset() {
        buffer.reset();
    }

    @Override
    public boolean markSupported() {
        return buffer.markSupported();
    }

    @Override
    public boolean isFinished() {
        return buffer.available() == 0;
    }

    @Override
    public boolean isReady() {
        return true;
    }

    @Override
    public void setReadListener(ReadListener readListener) {
        Objects.requireNonNull(readListener, "ReadListener must not be null");
        throw new IllegalStateException("Non-blocking reads are not supported");
    }

}
