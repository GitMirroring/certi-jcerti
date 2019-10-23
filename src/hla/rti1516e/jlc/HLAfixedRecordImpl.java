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
import hla.rti1516e.encoding.DecoderException;
import hla.rti1516e.encoding.EncoderException;

public class HLAfixedRecordImpl extends DataElementBase
    implements hla.rti1516e.encoding.HLAfixedRecord {

    private ArrayList<DataElement> values;

    public HLAfixedRecordImpl() {
        values  = new ArrayList<DataElement>();
    }
    
    public HLAfixedRecordImpl(int size) {
        values  = new ArrayList<DataElement>(size);
    }

    public HLAfixedRecordImpl(DataElement e) {
        values  = new ArrayList<DataElement>();
        values.add(e);
    }
    
    public HLAfixedRecordImpl(DataElement[] elems) {
        values  = new ArrayList<DataElement>();
        values.addAll(Arrays.asList(elems));
    }
      
    public void add(DataElement e) {
        values.add(e);
    }
    
    public int getOctetBoundary() {
        /* at least 4 since we encode the size */
        int obound = 4;
        for (Iterator<DataElement> it = values.iterator(); it.hasNext();) {
            DataElement elem  = it.next();
            obound = Math.max(obound, elem.getOctetBoundary());
        }
        return obound;
    }

    public void encode(ByteWrapper byteWrapper) throws EncoderException {
       byteWrapper.align(getOctetBoundary());
       //Add padding at the end of each element EXCEPT the last 
       for (int i =0; i< this.values.size() -1; i++){
    	   DataElement e = this.values.get(i);
           e.encode(byteWrapper);
           int paddingSize = calculPaddingAfterEachElements(e.getEncodedLength(), this.getOctetBoundary());
           if(paddingSize > 0) {
        	   byte[] paddingBytes = new byte[paddingSize];
        	   for(int j =0; j<paddingSize; j++) paddingBytes[j] = 0;
        	   byteWrapper.put(paddingBytes);
           }
       }
       //last element without padding
       this.values.get(this.values.size()-1).encode(byteWrapper);
       
       
    }

    public int getEncodedLength() {
        int elength = 0;
        for (DataElement e :this.values) {
           elength += e.getEncodedLength() + calculPaddingAfterEachElements(e.getEncodedLength(), this.getOctetBoundary());
        }
        return elength;
    }

    public void decode(ByteWrapper byteWrapper) throws DecoderException {
        byteWrapper.align(getOctetBoundary());
        for (int i =0; i< this.values.size() -1; i++){
     	   	DataElement e = this.values.get(i);
        	e.decode(byteWrapper);
        	int paddingSize = calculPaddingAfterEachElements(e.getEncodedLength(), this.getOctetBoundary());
        	byteWrapper.advance(paddingSize);
        }
        this.values.get(this.values.size()-1).decode(byteWrapper);

    }
    
    public int calculPaddingAfterEachElements(int sizeElement, int octetBoundary) {
    	int padding ;
    	int r = sizeElement % octetBoundary;
    	if(r == 0) padding = 0;
    	else padding = octetBoundary - r;
    	return padding;
    }

    public int size() {
        return values.size();
    }

    public DataElement get(int index) {
        return values.get(index);
    }

    public Iterator<DataElement> iterator() {
        return values.iterator();
    }

    public void resize(int newSize) {
        values.ensureCapacity(newSize);
    }

}
