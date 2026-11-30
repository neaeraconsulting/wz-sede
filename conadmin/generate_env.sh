#!/bin/sh

# Check if sample.env exists
if [ ! -f "sample.env" ]; then
  echo "Error: sample.env template file not found!"
  exit 1
fi

echo "Generating .env file from template..."
cp sample.env .env.tmp

# Find all variables requiring input (in {{VARIABLE}} format)
REQUIRED_VARS=$(grep -o "{{[^}]*}}" .env.tmp | sed "s/{{//g; s/}}//g" | sort -u)

if [ -z "$REQUIRED_VARS" ]; then
  echo "No variables requiring input found."
else
  echo "Please provide values for required variables:"
  for VAR in $REQUIRED_VARS; do
    printf "Enter value for %s: " "$VAR"
    read -r VALUE
    
    # Use different sed syntax based on OS
    if [ "$(uname)" = "Darwin" ]; then  # macOS
      sed -i '' "s/{{$VAR}}/$VALUE/g" .env.tmp
    else  # Linux and others
      sed -i "s/{{$VAR}}/$VALUE/g" .env.tmp
    fi
  done
fi

# Move the temp file to the final destination
mv .env.tmp .env
echo ".env file generated successfully!"