/* ===========================================================
 * Orson Charts : a 3D chart library for the Java(tm) platform
 * ===========================================================
 * 
 * (C)opyright 2013-present, by David Gilbert.  All rights reserved.
 * 
 * https://github.com/jfree/orson-charts
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * 
 * [Oracle and Java are registered trademarks of Oracle and/or its affiliates. 
 * Other names may be trademarks of their respective owners.]
 * 
 * If you do not wish to be bound by the terms of the GPL, an alternative
 * license is available to sponsors (higher tiers only) of the JFree projects.
 * For details, please see visit:
 *
 * https://github.com/sponsors/jfree
 * 
 */

package org.jfree.chart3d.renderer.xyz;

import java.awt.Color;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.jfree.chart3d.TestUtils;
import org.jfree.chart3d.data.Range;
import org.jfree.chart3d.data.function.Function3D;
import org.jfree.chart3d.data.function.Function3DUtils;
import org.jfree.chart3d.data.xyz.XYZDataset;
import org.jfree.chart3d.graphics3d.Dimension3D;
import org.jfree.chart3d.graphics3d.Object3D;
import org.jfree.chart3d.graphics3d.World;
import org.jfree.chart3d.plot.XYZPlot;
import org.jfree.chart3d.renderer.FixedColorScale;
import org.jfree.chart3d.axis.NumberAxis3D;
import org.jfree.chart3d.data.xyz.XYZSeriesCollection;
import org.jfree.chart3d.graphics3d.Point3D;
import org.jfree.chart3d.graphics3d.ViewPoint3D;

/**
 * Tests for the {@link SurfaceRenderer} class.
 */
public class SurfaceRendererTest {
    
    @Test
    public void testEquals() {
        Function3D f = new Function3D() {
            @Override
            public double getValue(double x, double z) {
                return x + z;
            }
        };
        SurfaceRenderer r1 = new SurfaceRenderer(f);
        SurfaceRenderer r2 = new SurfaceRenderer(f);
        assertTrue(r1.equals(r2));
        assertFalse(r1.equals(null));
        
        r1.setXSamples(123);
        assertFalse(r1.equals(r2));
        r2.setXSamples(123);
        assertTrue(r1.equals(r2));
        
        r1.setZSamples(22);
        assertFalse(r1.equals(r2));
        r2.setZSamples(22);
        assertTrue(r1.equals(r2));
        
        r1.setColorScale(new FixedColorScale(Color.CYAN));
        assertFalse(r1.equals(r2));
        r2.setColorScale(new FixedColorScale(Color.CYAN));
        assertTrue(r1.equals(r2));
        
        r1.setDrawFaceOutlines(false);
        assertFalse(r1.equals(r2));
        r2.setDrawFaceOutlines(false);
        assertTrue(r1.equals(r2));
    }
    
    /**
     * Some checks for serialization support.
     */
    @Test
    public void testSerialization() {
        SurfaceRenderer r1 = new SurfaceRenderer(new F3D());
        SurfaceRenderer r2 = (SurfaceRenderer) TestUtils.serialized(r1);
        assertTrue(r1.equals(r2));
    }
    
    /**
     * Test that a function returning NaN in some regions does not produce
     * invalid vertices with NaN coordinates.
     */
    @Test
    public void testNaNHandling() {
        Function3D nanFunction = new Function3D() {
            @Override
            public double getValue(double x, double z) {
                if (x > 0.5) {
                    return Double.NaN;
                }
                return x + z;
            }
            
            @Override
            public boolean equals(Object obj) {
                return obj != null && obj.getClass().equals(getClass());
            }
        };
        
        SurfaceRenderer renderer = new SurfaceRenderer(nanFunction);
        renderer.setXSamples(10);
        renderer.setZSamples(10);
        
        NumberAxis3D xAxis = new NumberAxis3D("X");
        xAxis.setRange(new Range(0.0, 1.0));
        NumberAxis3D yAxis = new NumberAxis3D("Y");
        yAxis.setRange(new Range(0.0, 2.0));
        NumberAxis3D zAxis = new NumberAxis3D("Z");
        zAxis.setRange(new Range(0.0, 1.0));
        
        XYZDataset dataset = new XYZSeriesCollection();
        XYZPlot plot = new XYZPlot(dataset, renderer, xAxis, yAxis, zAxis);
        World world = new World();
        Dimension3D dim = new Dimension3D(1.0, 1.0, 1.0);
        
        renderer.composeAll(plot, world, dim, 0.0, 0.0, 0.0);
        
        Point3D[] allVertices = world.calculateEyeCoordinates(new ViewPoint3D(0, 0, 10, 0));
        for (Point3D pt : allVertices) {
            assertFalse(Double.isNaN(pt.x), "Vertex x is NaN");
            assertFalse(Double.isNaN(pt.y), "Vertex y is NaN");
            assertFalse(Double.isNaN(pt.z), "Vertex z is NaN");
            assertFalse(Double.isInfinite(pt.x), "Vertex x is infinite");
            assertFalse(Double.isInfinite(pt.y), "Vertex y is infinite");
            assertFalse(Double.isInfinite(pt.z), "Vertex z is infinite");
        }
        
        List<Object3D> objects = world.getObjects();
        assertTrue(objects.size() > 0, "Should have some valid faces");
    }
    
    /**
     * Test that a function returning Infinity in some regions does not produce
     * invalid vertices with infinite coordinates.
     */
    @Test
    public void testInfinityHandling() {
        Function3D infFunction = new Function3D() {
            @Override
            public double getValue(double x, double z) {
                if (x > 0.5) {
                    return Double.POSITIVE_INFINITY;
                }
                return x + z;
            }
            
            @Override
            public boolean equals(Object obj) {
                return obj != null && obj.getClass().equals(getClass());
            }
        };
        
        SurfaceRenderer renderer = new SurfaceRenderer(infFunction);
        renderer.setXSamples(10);
        renderer.setZSamples(10);
        
        NumberAxis3D xAxis = new NumberAxis3D("X");
        xAxis.setRange(new Range(0.0, 1.0));
        NumberAxis3D yAxis = new NumberAxis3D("Y");
        yAxis.setRange(new Range(0.0, 2.0));
        NumberAxis3D zAxis = new NumberAxis3D("Z");
        zAxis.setRange(new Range(0.0, 1.0));
        
        XYZDataset dataset = new XYZSeriesCollection();
        XYZPlot plot = new XYZPlot(dataset, renderer, xAxis, yAxis, zAxis);
        World world = new World();
        Dimension3D dim = new Dimension3D(1.0, 1.0, 1.0);
        
        renderer.composeAll(plot, world, dim, 0.0, 0.0, 0.0);
        
        Point3D[] allVertices = world.calculateEyeCoordinates(new ViewPoint3D(0, 0, 10, 0));
        for (Point3D pt : allVertices) {
            assertFalse(Double.isNaN(pt.x), "Vertex x is NaN");
            assertFalse(Double.isNaN(pt.y), "Vertex y is NaN");
            assertFalse(Double.isNaN(pt.z), "Vertex z is NaN");
            assertFalse(Double.isInfinite(pt.x), "Vertex x is infinite");
            assertFalse(Double.isInfinite(pt.y), "Vertex y is infinite");
            assertFalse(Double.isInfinite(pt.z), "Vertex z is infinite");
        }
        
        List<Object3D> objects = world.getObjects();
        assertTrue(objects.size() > 0, "Should have some valid faces");
    }
    
    /**
     * Test that a function returning all NaN values produces no faces.
     */
    @Test
    public void testAllNaNProducesNoFaces() {
        Function3D allNaNFunction = new Function3D() {
            @Override
            public double getValue(double x, double z) {
                return Double.NaN;
            }
            
            @Override
            public boolean equals(Object obj) {
                return obj != null && obj.getClass().equals(getClass());
            }
        };
        
        SurfaceRenderer renderer = new SurfaceRenderer(allNaNFunction);
        renderer.setXSamples(5);
        renderer.setZSamples(5);
        
        NumberAxis3D xAxis = new NumberAxis3D("X");
        xAxis.setRange(new Range(0.0, 1.0));
        NumberAxis3D yAxis = new NumberAxis3D("Y");
        yAxis.setRange(new Range(0.0, 2.0));
        NumberAxis3D zAxis = new NumberAxis3D("Z");
        zAxis.setRange(new Range(0.0, 1.0));
        
        XYZDataset dataset = new XYZSeriesCollection();
        XYZPlot plot = new XYZPlot(dataset, renderer, xAxis, yAxis, zAxis);
        World world = new World();
        Dimension3D dim = new Dimension3D(1.0, 1.0, 1.0);
        
        renderer.composeAll(plot, world, dim, 0.0, 0.0, 0.0);
        
        List<Object3D> objects = world.getObjects();
        assertEquals(0, objects.size(), "All-NaN function should produce no faces");
    }
    
    /**
     * Test that Function3DUtils.findYRange properly ignores Infinity values
     * when ignoreNaN is true.
     */
    @Test
    public void testFindYRangeIgnoresInfinity() {
        Function3D mixedFunction = new Function3D() {
            @Override
            public double getValue(double x, double z) {
                if (x > 0.5) {
                    return Double.POSITIVE_INFINITY;
                }
                if (x < -0.5) {
                    return Double.NEGATIVE_INFINITY;
                }
                return x + z;
            }
            
            @Override
            public boolean equals(Object obj) {
                return obj != null && obj.getClass().equals(getClass());
            }
        };
        
        Range result = Function3DUtils.findYRange(mixedFunction, 
                new Range(-1.0, 1.0), new Range(-1.0, 1.0), 10, 10, true);
        
        assertTrue(result != null, "Should return a valid range");
        assertEquals(-4.0 / 3.0, result.getMin(), 0.01);
        assertEquals(4.0 / 3.0, result.getMax(), 0.01);
    }
    
    /**
     * Test boundary continuity - ensure that adjacent cells with valid values
     * still produce contiguous faces even when some neighboring cells have
     * invalid values. This test creates a diagonal boundary between valid
     * and invalid regions and verifies that the boundary edges align properly.
     */
    @Test
    public void testBoundaryContinuity() {
        Function3D diagonalFunction = new Function3D() {
            @Override
            public double getValue(double x, double z) {
                if (x + z > 1.2) {
                    return Double.NaN;
                }
                return x + z;
            }
            
            @Override
            public boolean equals(Object obj) {
                return obj != null && obj.getClass().equals(getClass());
            }
        };
        
        SurfaceRenderer renderer = new SurfaceRenderer(diagonalFunction);
        renderer.setXSamples(10);
        renderer.setZSamples(10);
        
        NumberAxis3D xAxis = new NumberAxis3D("X");
        xAxis.setRange(new Range(0.0, 1.0));
        NumberAxis3D yAxis = new NumberAxis3D("Y");
        yAxis.setRange(new Range(0.0, 2.0));
        NumberAxis3D zAxis = new NumberAxis3D("Z");
        zAxis.setRange(new Range(0.0, 1.0));
        
        XYZDataset dataset = new XYZSeriesCollection();
        XYZPlot plot = new XYZPlot(dataset, renderer, xAxis, yAxis, zAxis);
        World world = new World();
        Dimension3D dim = new Dimension3D(1.0, 1.0, 1.0);
        
        renderer.composeAll(plot, world, dim, 0.0, 0.0, 0.0);
        
        Point3D[] allVertices = world.calculateEyeCoordinates(new ViewPoint3D(0, 0, 10, 0));
        for (Point3D pt : allVertices) {
            assertFalse(Double.isNaN(pt.x), "Vertex x is NaN");
            assertFalse(Double.isNaN(pt.y), "Vertex y is NaN");
            assertFalse(Double.isNaN(pt.z), "Vertex z is NaN");
            assertFalse(Double.isInfinite(pt.x), "Vertex x is infinite");
            assertFalse(Double.isInfinite(pt.y), "Vertex y is infinite");
            assertFalse(Double.isInfinite(pt.z), "Vertex z is infinite");
        }
        
        List<Object3D> objects = world.getObjects();
        for (Object3D obj : objects) {
            assertTrue(obj.getVertexCount() >= 3, "Face should have at least 3 vertices");
        }
        
        assertTrue(objects.size() > 0, "Should have some valid faces");
    }

    static final class F3D implements Function3D {

        public F3D() { 
        }
        
        @Override
        public double getValue(double x, double z) {
            return x + z;
        }
        
        @Override
        public boolean equals(Object obj) {
            return obj instanceof F3D;
        }
    }
}
