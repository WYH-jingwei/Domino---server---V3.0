package cn.edu.zut.storyanimation.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LottieAnimation {

    private String v;

    private double fr;

    private int ip;

    private int op;

    private int w;

    private int h;

    private String nm;

    private int ddd;

    private List<Asset> assets;

    private List<Layer> layers;

    private List<Marker> markers;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Asset {
        private String id;

        private int w;

        private int h;

        private String u;

        private String p;

        private List<Layer> layers;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Layer {
        private int ddd;

        private int ind;

        private int ty;

        private String nm;

        private int sr;

        private Map<String, Object> ks;

        private int ao;

        private List<Shape> shapes;

        private int ip;

        private int op;

        private int st;

        private int bm;

        private int parent;

        private List<Effect> ef;

        private List<Mask> masksProperties;

        private int tt;

        private List<Transform> t;

        @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Shape {
        private int ty;

        private int d;

        private String nm;

        private int cix;

        private int bm;

        private int ix;

        private String mn;

        private int hd;

        private List<Object> it;

        private Map<String, Object> c;

        private Map<String, Object> s;

        private Map<String, Object> p;

        private Map<String, Object> r;

        private Map<String, Object> a;

        private Map<String, Object> o;
    }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Effect {
            private int ty;

            private int nm;

            private int en;

            private int ef;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Mask {
            private int inv;

            private int mode;

            private int pt;

            private int o;

            private int x;

            private int c;

            private List<Object> f;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Transform {
            private Map<String, Object> o;

            private Map<String, Object> r;

            private Map<String, Object> p;

            private Map<String, Object> a;

            private Map<String, Object> s;

            private Map<String, Object> sk;

            private Map<String, Object> sa;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Marker {
        private String cm;

        private int tm;

        private int dr;

        private int id;
    }
}
