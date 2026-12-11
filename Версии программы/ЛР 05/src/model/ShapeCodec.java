package model;
import java.io.*;
interface ShapeCodec<T extends Shape> {
    void write(T shape, DataOutput out) throws IOException;
    T read(DataInput in) throws IOException;
}