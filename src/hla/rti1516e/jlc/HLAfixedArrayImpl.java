// ----------------------------------------------------------------------------
// CERTI - HLA RunTime Infrastructure
// Copyright (C) 2011 Eric Noulard
//
// This program is free software ; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public License
// as published by the Free Software Foundation ; either version 2 of
// the License, or (at your option) any later version.
//
// This program is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY ; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this program ; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// ----------------------------------------------------------------------------
package hla.rti1516e.jlc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

import hla.rti1516e.encoding.ByteWrapper;
import hla.rti1516e.encoding.DataElement;
import hla.rti1516e.encoding.DataElementFactory;
import hla.rti1516e.encoding.DecoderException;
import hla.rti1516e.encoding.EncoderException;

public class HLAfixedArrayImpl<T extends DataElement> extends DataElementBase
    implements hla.rti1516e.encoding.HLAfixedArray<T> {

    private ArrayList<T>          values;
    private DataElementFactory<T> efactory;

    public HLAfixedArrayImpl(int size) {
        values  = new ArrayList<T>(size);
        efactory = null;
    }
    
    public HLAfixedArrayImpl(T[] elements) {
        values = new ArrayList<T>(elements.length);
        values.addAll(Arrays.asList(elements));
        efactory = null;
    }

    public HLAfixedArrayImpl(DataElementFactory<T> factory, int size) {
        values   = new ArrayList<T>(size);
        efactory = factory;
    }
    
    public int getOctetBoundary() {
        /* at least 4 since we encode the size */
        int obound = 4;
        for (Iterator<T> it = values.iterator(); it.hasNext();) {
            T elem  = it.next();
            obound = Math.max(obound, elem.getOctetBoundary());
        }
        return obound;
    }
    
    public int calculPaddingAfterEachElement(int sizeElement, int octetBoundary) {
    	int padding ;
    	int r = sizeElement % octetBoundary;
    	if(r == 0) padding = 0;
    	else padding = octetBoundary - r;
    	return padding;
    }

    public void encode(ByteWrapper byteWrapper) throws EncoderException {
        byteWrapper.align(getOctetBoundary());

        //Encode each element EXCEPT last one, with padding
        for (int i = 0; i< this.values.size() - 1; i++) {
            T elem  = values.get(i);
            elem.encode(byteWrapper);
            int paddingSize = calculPaddingAfterEachElement(values.get(i).getEncodedLength(), this.getOctetBoundary()); 
            if(paddingSize > 0) {
            	byte[] paddingBytes = new byte[paddingSize];
          	    for(int j =0; j<paddingSize; j++) paddingBytes[j] = 0;
                byteWrapper.put(paddingBytes); 
             }
        }
        //Last element (without padding)
        this.values.get(this.values.size()-1).encode(byteWrapper);
     }    

    public int getEncodedLength() {
        int elength = 0;
        int padding = calculPaddingAfterEachElement(this.values.get(0).getEncodedLength(), this.getOctetBoundary());
        //size of with element (except last one) with padding
        for (int i = 0; i< this.values.size() - 1; i++) {
            T elem  = values.get(i);
            elength += elem.getEncodedLength();
            elength += padding;
        }
        //Last element (without padding)
        elength += this.values.get(this.values.size()-1).getEncodedLength();
        return elength;
    }
    
    /*
    public void decode(ByteWrapper byteWrapper) throws DecoderException {
        byteWrapper.align(getOctetBoundary());
        int nbElem = values.size();//byteWrapper.getInt();
        values.ensureCapacity(nbElem);
        // FIXME we may optimize this in order to avoid reallocation 
        // we should
        //  - verify size
        //  - trimToSize
        //  - clear 
        //  - add 
        //
        values.clear();
        for (int i = 0; i<nbElem - 1;++i) {
            T elem = efactory.createElement(i);
            elem.decode(byteWrapper);
            values.add(elem);
            //Pass the padding
            byteWrapper.advance(this.calculPaddingAfterEachElement(elem.getEncodedLength(), this.getOctetBoundary()));
        }
        //get last element
        T elem = efactory.createElement(nbElem - 1);
        elem.decode(byteWrapper);
        values.add(elem);     
    }
*/
    
    //With pre-determined structure
    public void decode(ByteWrapper byteWrapper) throws DecoderException {
        byteWrapper.align(getOctetBoundary());
        int nbElem = values.size();//byteWrapper.getInt();
        if(nbElem == 0) throw new DecoderException("HLAfixedArray is empty");
        int padding = this.calculPaddingAfterEachElement(this.values.get(0).getEncodedLength(), this.getOctetBoundary());
        for (int i = 0; i<nbElem - 1;++i) {
            this.values.get(i).decode(byteWrapper);
            //Pass the padding
            byteWrapper.advance(padding);
        }
        //get last element
        this.values.get(nbElem - 1).decode(byteWrapper);   
    }


    public void addElement(T dataElement) {
        values.add(dataElement);
    }

    public int size() {
        return values.size();
    }

    public T get(int index) {
        return values.get(index);
    }

    public Iterator<T> iterator() {
        return values.iterator();
    }

    public void resize(int newSize) {
        values.ensureCapacity(newSize);
    }

}
